package me.whizvox.skyislands.core;

import me.whizvox.skyislands.SkyIslands;
import me.whizvox.skyislands.island.IslandGroup;
import me.whizvox.skyislands.island.IslandGroups;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

import static me.whizvox.skyislands.SkyIslands.severe;

@NotNullByDefault
public class PluginConfiguration {

  private int saveInterval;
  private int defaultMaxIslands;
  private @Nullable Key defaultWorld;
  private int deletionUsage;
  private final IslandGroups groups;

  public PluginConfiguration(int saveInterval, @Nullable Key defaultWorld, int defaultMaxIslands, int deletionUsage, IslandGroups groups) {
    this.saveInterval = saveInterval;
    this.defaultWorld = defaultWorld;
    this.defaultMaxIslands = defaultMaxIslands;
    this.deletionUsage = deletionUsage;
    this.groups = groups;
  }

  public PluginConfiguration() {
    saveInterval = 10;
    defaultWorld = null;
    defaultMaxIslands = 1_000_000;
    deletionUsage = 2500;
    groups = new IslandGroups();
    groups.addGroup(new IslandGroup("default"));
  }

  public int getSaveInterval() {
    return saveInterval;
  }

  public void setSaveInterval(int minutes) {
    saveInterval = Math.clamp(minutes, 0, 360);
  }

  public int getDefaultMaxIslands() {
    return defaultMaxIslands;
  }

  public void setDefaultMaxIslands(int max) {
    defaultMaxIslands = Math.clamp(max, 0, Integer.MAX_VALUE);
  }

  public Optional<Key> getDefaultWorld() {
    return Optional.ofNullable(defaultWorld);
  }

  public void setDefaultWorld(@Nullable Key defaultWorld) {
    this.defaultWorld = defaultWorld;
  }

  public int getDeletionUsage() {
    return deletionUsage;
  }

  public void setDeletionUsage(int deletionUsage) {
    this.deletionUsage = Math.clamp(deletionUsage, 500, 10000);
  }

  public IslandGroups getGroups() {
    return groups;
  }

  public void load(Path filePath) {
    try {
      PluginConfiguration other = SkyIslands.readJson(filePath, PluginConfiguration.class);
      setSaveInterval(other.saveInterval);
      setDefaultMaxIslands(other.defaultMaxIslands);
      setDefaultWorld(other.defaultWorld);
      setDeletionUsage(other.deletionUsage);
      groups.reload(other.groups.getGroups());
    } catch (IOException e) {
      severe(e, "Could not load configuration file from {0}", filePath);
    }
  }

  public void save(Path filePath) {
    try {
      SkyIslands.writeJson(filePath, this);
    } catch (IOException e) {
      severe(e, "Could not save plugin configuration to {0}", filePath);
    }
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == null || getClass() != o.getClass()) return false;
    PluginConfiguration that = (PluginConfiguration) o;
    return saveInterval == that.saveInterval && defaultMaxIslands == that.defaultMaxIslands &&
        Objects.equals(defaultWorld, that.defaultWorld) && deletionUsage == that.deletionUsage &&
        Objects.equals(groups, that.groups);
  }

  @Override
  public int hashCode() {
    return Objects.hash(saveInterval, defaultMaxIslands, defaultWorld, deletionUsage, groups);
  }

  @Override
  public String toString() {
    return "PluginConfiguration{" +
        "saveInterval=" + saveInterval +
        ", defaultMaxIslands=" + defaultMaxIslands +
        ", defaultWorld=" + defaultWorld +
        ", deletionUsage=" + deletionUsage +
        ", groups=" + groups +
        '}';
  }

}
