package me.whizvox.skyislands.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import me.whizvox.skyislands.SkyIslands;
import me.whizvox.skyislands.island.Island;
import me.whizvox.skyislands.util.IslandHelper;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static me.whizvox.skyislands.SkyIslands.cmdex;

@NotNullByDefault
public class IslandByOwnerArgumentType implements CustomArgumentType.Converted<Island, String> {

  private IslandByOwnerArgumentType() {
  }

  @Override
  public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
    String[] tokens = builder.getRemaining().split(" ", 2);
    if (tokens.length == 1) {
      Bukkit.getOnlinePlayers().stream()
          .map(Player::getName)
          .filter(name -> name.toLowerCase().startsWith(builder.getRemainingLowerCase()))
          .sorted()
          .forEach(builder::suggest);
    } else {
      String playerName = tokens[0];
      IslandHelper.getOfflinePlayer(playerName).ifPresent(player -> {
        String slotStr = tokens[1];
        SkyIslands.getInstance().getIslandsWorldManager().getIslands(player.getUniqueId())
            .map(info -> info.island().getOwnerKey().slot())
            .sorted()
            .filter(slot -> Integer.toString(slot).startsWith(slotStr))
            .forEach(slot -> builder.suggest(playerName + " " + slot));
      });
    }
    return builder.buildFuture();
  }

  @Override
  public ArgumentType<String> getNativeType() {
    return StringArgumentType.greedyString();
  }

  @Override
  public Island convert(String nativeType) throws CommandSyntaxException {
    String[] tokens = nativeType.split(" ", 2);
    String playerName = tokens[0];
    OfflinePlayer player = IslandHelper.getOfflinePlayer(playerName)
        .orElseThrow(() -> cmdex("argument.generic.unknownOwner", Map.of("player", playerName)));
    if (tokens.length == 1) {
      return SkyIslands.getInstance().getIslandsWorldManager().getFirstIsland(player.getUniqueId())
          .orElseThrow(() -> cmdex("argument.generic.ownerHasNoIslands", Map.of("player", playerName)))
          .island();
    }
    int slot;
    try {
      slot = Integer.parseInt(tokens[1]);
    } catch (NumberFormatException ignored) {
      throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidInt().create(tokens[1]);
    }
    return SkyIslands.getInstance().getIslandsWorldManager().getIsland(new Island.OwnerKey(player.getUniqueId(), slot))
        .orElseThrow(() -> cmdex("argument.generic.islandNotFound"))
        .island();
  }

  public static IslandByOwnerArgumentType island() {
    return new IslandByOwnerArgumentType();
  }

  public static Island getIsland(CommandContext<?> context, String name) {
    return context.getArgument(name, Island.class);
  }

}
