package me.whizvox.skyislands.core.command.island;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.whizvox.skyislands.SkyIslands;
import me.whizvox.skyislands.command.SubCommand;
import me.whizvox.skyislands.core.command.admin.IslandSubCommand;
import me.whizvox.skyislands.island.Island;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

import static me.whizvox.skyislands.SkyIslands.cmdex;
import static me.whizvox.skyislands.SkyIslands.perm;

public class DeleteSubCommand extends SubCommand {

  public DeleteSubCommand() {
    super("delete", perm("delete"));
  }

  private static <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
    if ((context.getSource() instanceof CommandSourceStack source) && source.getSender() instanceof Player player) {
      SkyIslands.getInstance().getIslandsWorldManager().getIslands(player.getUniqueId())
          .map(info -> info.island().getOwnerKey().slot())
          .filter(slot -> String.valueOf(slot).startsWith(builder.getRemainingLowerCase()))
          .sorted()
          .forEach(builder::suggest);
    }
    return builder.buildFuture();
  }

  /**
   * Deletes a player's own island.
   * @param sender The player executing the command
   * @param slot The slot number of the island. If this is -1 and the player only has 1 island, the island is deleted.
   *             Otherwise, a {@link CommandSyntaxException} is thrown.
   * @throws CommandSyntaxException If either the sender doesn't have an island corresponding to the given slot or if
   * the slot is -1 and the sender has no islands.
   */
  public static int deleteIsland(Player sender, int slot) throws CommandSyntaxException {
    Island island;
    if (slot == -1) {
      island = SkyIslands.getInstance().getIslandsWorldManager().getFirstIsland(sender.getUniqueId())
          .orElseThrow(() -> cmdex("delete.fail.noIslands"))
          .island();
    } else {
      island = SkyIslands.getInstance().getIslandsWorldManager().getIsland(new Island.OwnerKey(sender.getUniqueId(), slot))
          .orElseThrow(() -> cmdex("delete.fail.notFound"))
          .island();
    }
    return IslandSubCommand.deleteIsland(sender, island);
  }

  @Override
  protected void doRegister(LiteralArgumentBuilder<CommandSourceStack> builder) {
    builder
        .then(Commands.argument("slot", IntegerArgumentType.integer())
            .suggests(DeleteSubCommand::listSuggestions)
            .executes(context -> deleteIsland(
                context.getSource().getPlayerOrThrow(),
                IntegerArgumentType.getInteger(context, "slot")
            ))
        )
        .executes(context -> deleteIsland(context.getSource().getPlayerOrThrow(), -1));
  }

}
