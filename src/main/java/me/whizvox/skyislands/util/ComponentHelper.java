package me.whizvox.skyislands.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static me.whizvox.skyislands.SkyIslands.tl;

public class ComponentHelper {

  public static Component location(Location loc) {
    return tl("general.location", Map.of(
        "x", "%.1f".formatted(loc.x()),
        "y", "%.1f".formatted(loc.y()),
        "z", "%.1f".formatted(loc.z()),
        "yaw", "%.1f".formatted(loc.getYaw()),
        "pitch", "%.1f".formatted(loc.getPitch()),
        "world_name", loc.getWorld().key()
    ));
  }

  public static Component xyz(Number x, Number y, Number z) {
    return tl("general.xyz", Map.of("x", x, "y", y, "z", z));
  }

  public static Component joining(String separator, Stream<ComponentLike> stream) {
    List<ComponentLike> list = stream.toList();
    if (list.isEmpty()) {
      return tl("general.emptyList");
    }
    return Component.join(JoinConfiguration.builder().separator(Component.text(separator)).build(), list);
  }

  public static Component playerName(UUID uuid) {
    OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
    if (offlinePlayer.getName() != null) {
      Player player = offlinePlayer.getPlayer();
      Component name;
      if (player != null) {
        name = player.displayName();
      } else {
        name = Component.text(offlinePlayer.getName());
      }
      return name.color(NamedTextColor.YELLOW);
    }
    return Component.text(uuid.toString()).color(NamedTextColor.RED);
  }

}
