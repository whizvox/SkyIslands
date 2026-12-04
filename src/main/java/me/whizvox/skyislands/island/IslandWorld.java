package me.whizvox.skyislands.island;

import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import me.whizvox.skyislands.SkyIslands;
import me.whizvox.skyislands.util.*;
import org.bukkit.*;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.joml.Vector2i;
import org.joml.Vector3i;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Stream;

import static me.whizvox.skyislands.SkyIslands.tl;

public final class IslandWorld {

  private final NamespacedKey worldKey;
  private final Lazy<World> world;
  private final IslandWorldProperties properties;
  private final Int2ObjectMap<IslandInfo> islandsIdMap;
  private final Object2ObjectMap<Vector2i, IslandInfo> islandsPositionMap;
  private final Object2ObjectMap<UUID, List<IslandInfo>> islandsOwnersMap;
  private final Map<Island.OwnerKey, IslandInfo> islandsOwnerKeysMap;
  private Location lobby;
  private int lastAssignedId;

  public IslandWorld(NamespacedKey worldKey,
                     IslandWorldProperties properties,
                     List<Island> islands,
                     Location lobby,
                     int lastAssignedId) {
    this.worldKey = worldKey;
    world = Lazy.of(() -> Objects.requireNonNull(Bukkit.getWorld(worldKey), "Unknown world: " + worldKey));
    this.properties = properties;
    this.lobby = lobby;
    this.lastAssignedId = lastAssignedId;
    islandsIdMap = new Int2ObjectOpenHashMap<>();
    islandsPositionMap = new Object2ObjectOpenHashMap<>();
    islandsOwnersMap = new Object2ObjectOpenHashMap<>();
    islandsOwnerKeysMap = new Object2ObjectOpenHashMap<>();
    islands.forEach(island -> {
      Vector2i pos = getIslandPosition(island.worldKey.id());
      var areas = getPlotAndBuildAreas(pos);
      IslandInfo info = new IslandInfo(island, areas.first(), areas.second());
      islandsIdMap.put(island.worldKey.id(), info);
      islandsPositionMap.put(pos, info);
      islandsOwnersMap.computeIfAbsent(island.getOwnerKey().player(), _ -> new ArrayList<>()).add(info);
      islandsOwnerKeysMap.put(island.getOwnerKey(), info);
    });
  }

  public IslandWorld(NamespacedKey worldKey, Location lobby, IslandWorldProperties properties) {
    this(worldKey, properties, List.of(), lobby, 0);
  }

  public NamespacedKey getWorldKey() {
    return worldKey;
  }

  public World getWorld() {
    return world.get();
  }

  public IslandWorldProperties getProperties() {
    return properties;
  }

  public Stream<IslandInfo> getIslands() {
    return islandsIdMap.values().stream();
  }

  public Location getLobby() {
    return lobby.clone();
  }

  public int getLastAssignedId() {
    return lastAssignedId;
  }

  public Vector2i getIslandPosition(int id) {
    if (id == 0) {
      return new Vector2i(0, 0);
    }
    int radius = (int) ((Math.sqrt(id) - 1) / 2) + 1;
    int offset = (int) Math.pow((radius - 1) * 2 + 1, 2);
    int ringIndex = id - offset;
    int part = ringIndex / (radius * 2);
    return switch (part) {
      case 0 -> new Vector2i(-radius + ringIndex, -radius);
      case 1 -> new Vector2i(radius, -radius + ringIndex % (radius * 2));
      case 2 -> new Vector2i(radius - ringIndex % (radius * 2), radius);
      default -> new Vector2i(-radius, radius - ringIndex % (radius * 2));
    };
  }

  private Pair<Box2d, Box2d> getPlotAndBuildAreas(Vector2i pos) {
    Box2d plotArea = new Box2d(
        pos.x * 16 * properties.getPlotSize(),
        pos.y * 16 * properties.getPlotSize(),
        (pos.x + 1) * 16 * properties.getPlotSize(),
        (pos.y + 1) * 16 * properties.getPlotSize()
    );
    int delta = (properties.getPlotSize() - properties.getBuildLimitSize()) / 2;
    Box2d buildArea = new Box2d(
        plotArea.x1() + delta * 16,
        plotArea.z1() + delta * 16,
        plotArea.x1() + (delta + properties.getBuildLimitSize()) * 16,
        plotArea.z1() + (delta + properties.getBuildLimitSize()) * 16
    );
    return Pair.of(plotArea, buildArea);
  }

  public Optional<IslandInfo> getIslandIdByLocation(Location loc) {
    if (loc.getWorld().getKey().equals(worldKey)) {
      Chunk chunk = loc.getChunk();
      Vector2i position = new Vector2i(chunk.getX() / properties.getPlotSize(),
          chunk.getZ() / properties.getPlotSize());
      return Optional.ofNullable(islandsPositionMap.get(position));
    }
    return Optional.empty();
  }

  public List<IslandInfo> getIslandsByOwner(UUID playerId) {
    return Collections.unmodifiableList(islandsOwnersMap.getOrDefault(playerId, List.of()));
  }

  public Optional<IslandInfo> getIsland(int id) {
    return Optional.ofNullable(islandsIdMap.get(id));
  }

  public Optional<IslandInfo> getIsland(Island.OwnerKey key) {
    return Optional.ofNullable(islandsOwnerKeysMap.get(key));
  }

  public boolean setLobby(Location lobby) {
    if (!lobby.getWorld().getKey().equals(worldKey)) {
      this.lobby = lobby;
      return true;
    }
    return false;
  }

  /**
   * Creates a new island with a specified owner.
   * <br>
   * <b>Important to note!</b> This does NOT check for permissions nor whether the slot is valid.
   *
   * @param owner The owner of the island
   * @param slot The owner's island slot
   * @return The newly-created island, or empty if the maximum number of islands has been reached
   */
  public Optional<IslandInfo> createIsland(Player owner, int slot) {
    int id = lastAssignedId;
    do {
      id++;
    } while (islandsIdMap.containsKey(id));
    if (id > properties.getMaxIslands()) {
      return Optional.empty();
    }
    Vector2i position = getIslandPosition(id);
    // sanity check
    if (islandsPositionMap.containsKey(position)) {
      throw new IllegalStateException(
          "Island position is somehow taken even though the ID is not: id=%d, position=%s".formatted(id, position)
      );
    }
    var areas = getPlotAndBuildAreas(position);
    Island.OwnerKey ok = new Island.OwnerKey(owner.getUniqueId(), slot);
    Island.WorldKey wk = new Island.WorldKey(worldKey, id);
    Vector2i center = areas.right().getCenter();
    Island island = new Island(ok, wk, new AnyLocation(center.x + 0.5, 64, center.y + 0.5));
    IslandInfo info = new IslandInfo(island, areas.first(), areas.second());
    Vector3i offset = properties.getStructureOffset();
    var structSize = properties.getStructure().getSize();
    properties.getStructure().place(island.getHome().subtract(structSize.multiply(0.5)).add(offset.x, offset.y, offset.z), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0F, new Random());
    islandsIdMap.put(id, info);
    islandsPositionMap.put(position, info);
    islandsOwnersMap.computeIfAbsent(owner.getUniqueId(), _ -> new ArrayList<>()).add(info);
    islandsOwnerKeysMap.put(ok, info);
    lastAssignedId = id;
    return Optional.of(info);
  }

  /**
   * Deletes an island from this world and teleports all affected players to the lobby.
   * <br>
   * <b>This will block the current thread</b> until all players are finished teleporting.
   * @param id The ID of the island to delete
   * @return The result of attempting to delete the island
   */
  IslandDeletionResult deleteIsland(int id) {
    IslandInfo island = islandsIdMap.get(id);
    if (island != null) {
      Vector2i center = island.plotArea().getCenter();
      List<Player> failedTeleports = new ArrayList<>();
      world.get().getNearbyPlayers(new Location(world.get(), center.x, 64, center.y), properties.getPlotSize() / 2.0)
          .forEach(player -> {
            if (player.teleport(lobby, PlayerTeleportEvent.TeleportCause.PLUGIN)) {
              player.sendMessage(tl("lobby.teleport"));
            } else {
              failedTeleports.add(player);
            }
          });
      if (failedTeleports.isEmpty()) {
        IslandInfo removed = islandsIdMap.remove(id);
        islandsPositionMap.remove(getIslandPosition(id));
        List<IslandInfo> islands = islandsOwnersMap.get(removed.island().getOwnerKey().player());
        islands.removeIf(i -> i.island().worldKey.equals(removed.island().worldKey));
        if (islands.isEmpty()) {
          islandsOwnersMap.remove(removed.island().getOwnerKey().player());
        }
        islandsOwnerKeysMap.remove(removed.island().getOwnerKey());
        ClearRegionRunnable.start(SkyIslands.getInstance(),
            world.get(),
            island.buildArea().x1() >> 4,
            island.buildArea().z1() >> 4,
            island.buildArea().x2() >> 4,
            island.buildArea().z2() >> 4,
            Duration.of(2500, ChronoUnit.MICROS),
            duration -> {
              SkyIslands.info("Finished deleting region in {0}", duration.toString());
              lastAssignedId = id;
            }
        );
        return IslandDeletionResult.SUCCESS;
      }
      return IslandDeletionResult.failedTeleport(failedTeleports);
    }
    return IslandDeletionResult.NOT_FOUND;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) return false;
    IslandWorld that = (IslandWorld) o;
    return lastAssignedId == that.lastAssignedId &&
        worldKey.equals(that.worldKey) &&
        properties.equals(that.properties) &&
        islandsIdMap.values().stream().allMatch(info -> Objects.equals(info, that.islandsIdMap.get(info.island().worldKey.id()))) &&
        lobby.equals(that.lobby);
  }

  @Override
  public int hashCode() {
    return Objects.hash(worldKey, properties, islandsIdMap, islandsPositionMap, islandsOwnersMap, islandsOwnerKeysMap, lobby, lastAssignedId);
  }

  @Override
  public String toString() {
    return "IslandWorld{" +
        "worldKey=" + worldKey +
        ", properties=" + properties +
        ", islandsIdMap=" + islandsIdMap +
        ", islandsPositionMap=" + islandsPositionMap +
        ", islandsOwnersMap=" + islandsOwnersMap +
        ", islandsOwnerKeysMap=" + islandsOwnerKeysMap +
        ", lobby=" + lobby +
        ", lastAssignedId=" + lastAssignedId +
        '}';
  }

  public record IslandDeletionResult(boolean found, MassTeleportResult teleportResult) {

    public boolean isSuccess() {
      return found && teleportResult.failedTeleports().isEmpty();
    }

    public static final IslandDeletionResult NOT_FOUND = new IslandDeletionResult(false, MassTeleportResult.EMPTY);

    public static final IslandDeletionResult SUCCESS = new IslandDeletionResult(true, MassTeleportResult.EMPTY);

    public static IslandDeletionResult failedTeleport(List<Player> failed) {
      return new IslandDeletionResult(true, new MassTeleportResult(failed));
    }

  }

}
