package me.whizvox.skyislands.util;

import org.bukkit.entity.Player;

import java.util.List;

public record MassTeleportResult(List<Player> failedTeleports) {

  public static final MassTeleportResult EMPTY = new MassTeleportResult(List.of());

}
