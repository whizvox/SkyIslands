package me.whizvox.skyislands.core.command.admin;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.whizvox.skyislands.SkyIslands;
import me.whizvox.skyislands.command.SubCommand;
import me.whizvox.skyislands.command.argument.IslandByOwnerArgumentType;
import me.whizvox.skyislands.command.argument.IslandWorldArgumentType;
import me.whizvox.skyislands.island.Island;
import me.whizvox.skyislands.util.AnyLocation;
import me.whizvox.skyislands.util.ComponentHelper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;
import static me.whizvox.skyislands.SkyIslands.cmdex;
import static me.whizvox.skyislands.SkyIslands.tl;

@NotNullByDefault
public class IslandSubCommand extends SubCommand {

  public IslandSubCommand() {
    super("island");
  }

  public static int displayIslandInfo(CommandSender sender, Island island) {
    OfflinePlayer owner = Bukkit.getOfflinePlayer(island.getOwnerKey().player());
    String ownerName = Objects.requireNonNullElse(owner.getName(), "(unknown)");
    Component ownerDisplayName = ComponentHelper.playerName(owner.getUniqueId());
    Component ownerUuid = Component.text(owner.getUniqueId().toString());
    AnyLocation home = island.getAnyHome();
    sender.sendMessage(tl("admin.info", Map.ofEntries(
        Map.entry("owner", ownerDisplayName),
        Map.entry("owner_name", ownerName),
        Map.entry("owner_uuid", ownerUuid),
        Map.entry("slot", island.getOwnerKey().slot()),
        Map.entry("world", island.worldKey.world().value()),
        Map.entry("world_id", island.worldKey.id()),
        Map.entry("home", ComponentHelper.xyz(home.x(), home.y(), home.z())),
        Map.entry("members", ComponentHelper.joining(", ", island.getMembers().stream().map(ComponentHelper::playerName))),
        Map.entry("co_owners", ComponentHelper.joining(", ", island.getCoOwners().stream().map(ComponentHelper::playerName))),
        Map.entry("permissions", ComponentHelper.joining(", ", island.getVisitorPermissions().stream().map(p -> Component.text(p.str).color(NamedTextColor.YELLOW)))),
        Map.entry("created", DateTimeFormatter.ISO_DATE.format(island.created))
    )));
    return SINGLE_SUCCESS;
  }

  public static int deleteIsland(CommandSender sender, Island island) {
    var result = SkyIslands.getInstance().getIslandsWorldManager().deleteIsland(island);
    if (result.isSuccess()) {
      sender.sendMessage(tl("delete.success"));
    } else if (!result.teleportResult().failedTeleports().isEmpty()) {
      Component playersList = ComponentHelper.joining(", ", result.teleportResult().failedTeleports().stream()
          .map(Player::displayName)
      );
      sender.sendMessage(tl("delete.fail.teleport", Map.of("players", playersList)));
    } else {
      throw new IllegalStateException("Could not delete player's island: worldKey=%s, ownerKey=%s".formatted(island.worldKey, island.getOwnerKey()));
    }
    return SINGLE_SUCCESS;
  }

  @Override
  protected void doRegister(LiteralArgumentBuilder<CommandSourceStack> builder) {
    builder
        .then(Commands.literal("info")
            .then(Commands.literal("owner")
                .then(Commands.argument("island", IslandByOwnerArgumentType.island())
                    .executes(context -> displayIslandInfo(
                        context.getSource().getSender(),
                        IslandByOwnerArgumentType.getIsland(context, "island")
                    ))
                )
            )
            .then(Commands.literal("world")
                .then(Commands.argument("world", IslandWorldArgumentType.islandWorld())
                    .then(Commands.argument("id", IntegerArgumentType.integer(1))
                        .executes(context -> displayIslandInfo(
                            context.getSource().getSender(),
                            SkyIslands.getInstance().getIslandsWorldManager().getIsland(new Island.WorldKey(
                                IslandWorldArgumentType.getIslandWorld(context, "world").getWorldKey(),
                                IntegerArgumentType.getInteger(context, "id")
                            )).orElseThrow(() -> cmdex("argument.generic.islandNotFound")).island()
                        ))
                    )
                )
            )
        )
        .then(Commands.literal("delete")
            .then(Commands.literal("owner")
                .then(Commands.argument("island", IslandByOwnerArgumentType.island())
                    .executes(context -> deleteIsland(
                        context.getSource().getSender(),
                        IslandByOwnerArgumentType.getIsland(context, "island")
                    ))
                )
            )
            .then(Commands.literal("world")
                .then(Commands.argument("world", IslandWorldArgumentType.islandWorld())
                    .then(Commands.argument("id", IntegerArgumentType.integer(1))
                        .executes(context -> deleteIsland(
                            context.getSource().getSender(),
                            SkyIslands.getInstance().getIslandsWorldManager().getIsland(new Island.WorldKey(
                                IslandWorldArgumentType.getIslandWorld(context, "world").getWorldKey(),
                                IntegerArgumentType.getInteger(context, "id")
                            )).orElseThrow(() -> cmdex("argument.generic.islandNotFound")).island()
                        ))
                    )
                )
            )
        );
  }

}
