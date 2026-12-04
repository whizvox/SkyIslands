package me.whizvox.skyislands.util;

import me.whizvox.skyislands.SkyIslands;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.function.Consumer;

@NotNullByDefault
public class ClearRegionRunnable extends BukkitRunnable {

  private final int minChunkX, minChunkZ, maxChunkX, maxChunkZ;
  private final Duration maxUsagePerTick;
  private final @Nullable Consumer<Duration> onComplete;
  private final World world;
  private final int totalChunks;

  private @Nullable Instant start;
  private int currentChunkX, currentChunkZ;
  private @Nullable Chunk chunk;
  private int localX, localZ;
  private int currentY;
  private int currentChunks;

  public ClearRegionRunnable(World world, int x1, int z1, int x2, int z2, Duration maxUsagePerTick, @Nullable Consumer<Duration> onComplete) {
    this.world = world;
    this.minChunkX = Math.min(x1, x2);
    this.minChunkZ = Math.min(z1, z2);
    this.maxChunkX = Math.max(x1, x2);
    this.maxChunkZ = Math.max(z1, z2);
    this.maxUsagePerTick = maxUsagePerTick;
    this.onComplete = onComplete;
    totalChunks = (maxChunkX - minChunkX + 1) * (maxChunkZ - minChunkZ + 1);
    start = null;
    currentChunkX = x1;
    currentChunkZ = z1;
    chunk = world.getChunkAt(0, 0);
    localX = 0;
    localZ = 0;
    currentY = world.getMaxHeight() - 1;
    currentChunks = 0;
  }

  private boolean nextChunk() {
    localX = 0;
    localZ = 0;
    currentY = world.getMaxHeight() - 1;
    currentChunks++;
    if (currentChunks % 50 == 0) {
      SkyIslands.info("Chunk deletion progress: {0}/{1} ({2}%)", currentChunks, totalChunks, String.format("%.1f", (float) currentChunks / totalChunks * 100.0F));
    }
    currentChunkZ++;
    if (currentChunkZ > maxChunkZ) {
      currentChunkZ = minChunkZ;
      currentChunkX++;
      // run out of chunks to process
      if (currentChunkX > maxChunkX) {
        cancel();
        if (onComplete != null) {
          assert start != null;
          onComplete.accept(Duration.between(start, Instant.now()));
        }
        return true;
      }
    }
    updateChunk();
    return false;
  }

  private void updateChunk() {
    chunk = world.getChunkAt(currentChunkX, currentChunkZ);
    // remove all non-player entities in current chunk
    for (Entity entity : chunk.getEntities()) {
      if (!(entity instanceof Player)) {
        entity.remove();
      }
    }
  }

  @Override
  public void run() {
    Instant currentStart = Instant.now();
    if (start == null) {
      start = currentStart;
      updateChunk();
    }
    while (Duration.between(currentStart, Instant.now()).compareTo(maxUsagePerTick) < 0) {
      assert chunk != null;
      if (!chunk.isGenerated()) {
        if (nextChunk()) {
          break;
        }
        continue;
      }
      Block block = chunk.getBlock(localX, currentY, localZ);
      // don't deal with air blocks
      if (!block.getType().isAir()) {
        // clear any applicable inventories
        if (block.getState(false) instanceof Container container) {
          container.getInventory().clear();
        }
        block.setType(Material.AIR, false);
      }
      // change, in order:
      // - z++
      // - x++
      // - y--
      // - chunkZ++
      // - chunkX++
      localZ++;
      if (localZ >= 16) {
        localZ = 0;
        localX++;
        if (localX >= 16) {
          localX = 0;
          currentY--;
          if (currentY < world.getMinHeight()) {
            if (nextChunk()) {
              break;
            }
          }
        }
      }
    }
  }

  public static ClearRegionRunnable start(Plugin plugin, World world, int x1, int z1, int x2, int z2,
                                          Duration maxUsagePerTick, @Nullable Consumer<Duration> onComplete) {
    var task = new ClearRegionRunnable(world, x1, z1, x2, z2, maxUsagePerTick, onComplete);
    task.runTaskTimer(plugin, 1L, 1L);
    return task;
  }

}
