package me.whizvox.skyislands.util;

import me.whizvox.skyislands.SkyIslands;
import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@NotNullByDefault
public class IslandHelper {

  private static <T extends OfflinePlayer> Optional<T> getPlayer(String playerStr, Function<UUID, Optional<T>> uuidGetter, Function<String, Optional<T>> nameGetter) {
    if (playerStr.length() == 36) {
      try {
        UUID playerId = UUID.fromString(playerStr);
        var player = uuidGetter.apply(playerId);
        if (player.isPresent()) {
          return player;
        }
      } catch (IllegalArgumentException ignored) {}
    }
    return nameGetter.apply(playerStr);
  }

  public static Optional<OfflinePlayer> getOfflinePlayer(String playerStr) {
    return getPlayer(
        playerStr,
        uuid -> Arrays.stream(Bukkit.getOfflinePlayers()).filter(p -> p.getUniqueId().equals(uuid)).findAny(),
        name -> Optional.ofNullable(Bukkit.getOfflinePlayerIfCached(name))
    );
  }

  public static Optional<Player> getPlayer(String playerStr) {
    return getPlayer(
        playerStr,
        uuid -> Optional.ofNullable(Bukkit.getPlayer(uuid)),
        name -> Optional.ofNullable(Bukkit.getPlayerExact(name))
    );
  }

  public static int getMaxPossibleIslands(int worldBorderSize, int plotSize) {
    return (worldBorderSize / plotSize) * (worldBorderSize / plotSize);
  }

  public static WorldCreator getVoidWorldCreator(NamespacedKey key) {
    return new WorldCreator(key)
        .type(WorldType.NORMAL)
        .biomeProvider(new BiomeProvider() {
          @Override
          public Biome getBiome(WorldInfo worldInfo, int x, int y, int z) {
            return Biome.PLAINS;
          }
          @Override
          public List<Biome> getBiomes(WorldInfo worldInfo) {
            return List.of(Biome.PLAINS);
          }
        })
        .generator(new ChunkGenerator() {});
  }

  public static void deleteChunks(World world, int x1, int z1, int x2, int z2) {
    // unload all affected chunks first
    for (int x = x1; x <= x2; x++) {
      for (int z = z1; z <= z2; z++) {
        for (Plugin plugin : world.getPluginChunkTickets(x, z)) {
          // prevent any plugins from holding onto this chunk before unloading it
          world.removePluginChunkTicket(x, z, plugin);
        }
        if (!world.unloadChunk(x, z, false)) {
          SkyIslands.warning("Could not delete chunk ({0}, {1}) in {2}", x, z, world.key());
          return;
        }
      }
    }
    Bukkit.getScheduler().runTaskAsynchronously(SkyIslands.getInstance(), () -> {
      // mca files are grouped by 32x32 chunks, so figure out the region files first
      final int regionX1 = x1 >> 5;
      final int regionZ1 = z1 >> 5;
      final int regionX2 = x2 >> 5;
      final int regionZ2 = z2 >> 5;
      for (int regionX = regionX1; regionX <= regionX2; regionX++) {
        for (int regionZ = regionZ1; regionZ <= regionZ2; regionZ++) {
          // world/region, world/entities, and world/poi all contain region data to zero out
          for (String folder : new String[] {"region", "entities", "poi"}) {
            Path mcaPath = world.getWorldFolder().toPath().resolve(folder).resolve("r.%d.%d.mca".formatted(regionX, regionZ));
            if (Files.exists(mcaPath)) {
              try (RandomAccessFile raf = new RandomAccessFile(mcaPath.toFile(), "rw")) {
                SkyIslands.info("Writing to mca file at {0}", mcaPath);
                // figure out where to write to in the file
                final int localX1, localZ1, localX2, localZ2;
                if (regionX == regionX1) {
                  localX1 = x1 & 31;
                } else {
                  localX1 = 0;
                }
                if (regionZ == regionZ1) {
                  localZ1 = z1 & 31;
                } else {
                  localZ1 = 0;
                }
                if (regionX == regionX2) {
                  localX2 = x2 & 31;
                } else {
                  localX2 = 31;
                }
                if (regionZ == regionZ2) {
                  localZ2 = z2 & 31;
                } else {
                  localZ2 = 31;
                }
                for (int localZ = localZ1; localZ <= localZ2; localZ++) {
                  for (int localX = localX1; localX <= localX2; localX++) {
                    // don't write to the file if it is incomplete
                    if (raf.length() >= 8192) {
                      int offset = (localX + localZ * 32) * 4;
                      raf.seek(offset);
                      raf.writeInt(0);
                      // also zero out modify date
                      raf.seek(offset + 4096);
                      raf.writeInt(0);
                    }
                  }
                }
              } catch (IOException e) {
                SkyIslands.severe(e, "Could not write to file at {0}", mcaPath);
              }
            }
          }
        }
      }
    });
  }

}
