package me.whizvox.skyislands.core;

import me.whizvox.skyislands.i18n.Messages;

public class DefaultMessages {

    private final Messages messages;

    public DefaultMessages() {
        this.messages = new Messages();
        addAll();
    }

    public Messages getMessages() {
        return messages;
    }

    private void minimsg(String key, String message) {
        messages.miniMessageTranslations().put("skyislands." + key, message);
    }

    private void msgfmt(String key, String message) {
        messages.messageFormatTranslations().put("skyislands." + key, message);
    }

    private void addAll() {
        minimsg("general.emptyList", "<italic>(empty)</italic>");
        minimsg("general.notSet", "<red>NOT SET</red>");
        minimsg("general.xyz", "<yellow><x></yellow>, <yellow><y></yellow>, <yellow><z></yellow>");
        minimsg("general.location", "<yellow><x></yellow>, <yellow><y></yellow>, <yellow><z></yellow> (<aqua><yaw></aqua>, <aqua><pitch></aqua>) in <yellow><world_name></yellow>");
        minimsg("general.islandGroup", "<aqua><hover:show_text:'Display Name: <display_name><newline>Max Islands: <yellow><max_islands></yellow><newline>Max Members: <yellow><max_members></yellow><newline>Max Visitors: <yellow><max_visitors></yellow>'><name></hover></aqua>");
        minimsg("general.islandWorld", "<hover:show_text:'<i>Click to show detailed info</i>'><yellow><u><name></u></yellow></hover>");
        minimsg("general.clickToRun", "<i>Click to run</i>");
        minimsg("command.version", "<bold>[<gradient:blue:aqua>SkyIslands</gradient>]</bold> Version: <yellow><version></yellow>");
        minimsg("create.success.self", "Island successfully created! Run <command> to go there.");
        minimsg("create.success.other", "Successfully created an island for <yellow><player></yellow>.");
        minimsg("create.worldAlreadyExists", "There already exists a sky island world: <yellow><world></yellow>");
        minimsg("create.worldNameConflict", "There already exists a world with that name");
        minimsg("create.noIslandsAllowed", "You are not allowed to create any sky islands.");
        minimsg("create.maxPlayerIslands", "Maximum number of islands reached: <yellow><value></yellow>");
        minimsg("create.maxWorldIslands", "That world has run out of available islands!");
        minimsg("create.noDefaultWorld", "You must specify the world you wish to create your island in.");
        minimsg("create.noWorlds", "Cannot create an island as there are no island worlds.");
        minimsg("teleport.success", "<green>Teleport successful!</green>");
        minimsg("teleport.success.other", "<green>Successfully teleported </green><yellow><player></yellow>");
        minimsg("teleport.fail", "<red>Teleport failed!</red>");
        minimsg("teleport.fail.other", "<red>Failed to teleport <yellow><player></yellow>. Do they have any passengers?</red>");
        minimsg("teleport.fail.subtitle", "<red>Perhaps you have some passengers on you?</red>");
        minimsg("home.noIslands", "You have no islands to teleport to");
        minimsg("home.noIslands.other", "That player has no islands to teleport to");
        minimsg("delete.fail.noIslands", "You do not have any islands to delete");
        minimsg("delete.fail.notFound", "You do not own an island in slot <slot>");
        minimsg("delete.fail.teleport", "Could not delete island as the following players could not be teleported out: <players>");
        minimsg("delete.success", "Island was successfully deleted");
        minimsg("info", """
            [<gradient:blue:aqua>SkyIslands</gradient>] Island Information:
            - Owner: <yellow><owner></yellow>, Slot: <aqua><slot></aqua>
            - World: <yellow><world></yellow>, ID: <aqua><world_id></aqua>
            - Members: <members>
            - Co-Owners: <co_owners>""");
        minimsg("admin.info", """
            [<gradient:blue:aqua>SkyIslands</gradient>] Island Information:
            - Owner: <yellow><owner></yellow>, Slot: <aqua><slot></aqua>
            - World: <yellow><world></yellow>, ID: <aqua><world_id></aqua>
            - Home: <home>
            - Members: <members>
            - Co-Owners: <co_owners>
            - Visitor Permissions: <permissions>
            - Created: <created>""");
        minimsg("admin.setup.success", "A new sky island world has been set up. Run <click:run_command:'/island setup help'><yellow>/island setup help</yellow></click> for more information.");
        minimsg("admin.setup.alreadySettingUp", "A sky island world is already being set up.");
        minimsg("admin.setup.alreadyExists", "A sky island world already exists. You cannot have more than one per server.");
        minimsg("admin.setup.noneFound", "No sky island world is currently being set up.");
        minimsg("admin.setup.set.worldName", "World name has been updated");
        minimsg("admin.setup.set.lobby", "Lobby location has been updated");
        minimsg("admin.setup.set.plotDiameter", "Plot size has been updated");
        minimsg("admin.setup.set.buildAreaDiameter", "Build area size has been updated");
        minimsg("admin.setup.set.maxIslands", "Max island count has been updated");
        minimsg("admin.setup.set.worldBorderDiameter", "World border size has been updated");
        minimsg("admin.setup.set.defaultPermission", "Default visitor permission has been toggled");
        minimsg("admin.setup.info", """
            <gray>=-=</gray> <aqua><b>Information for Sky Island World</b></aqua> <gray>=-=</gray>
            <click:suggest_command:'/island setup set name '><green>[+]</green></click> World Name: <yellow><world_name></yellow>
            <click:suggest_command:'/island setup set lobby '><green>[+]</green></click> Lobby Location: <lobby>
            <click:suggest_command:'/island setup set worldBorder '><green>[+]</green></click> World Border Diameter: <yellow><world_border></yellow> chunks
            <click:suggest_command:'/island setup set plot '><green>[+]</green></click> Plot Diameter: <yellow><plot></yellow> chunks
            <click:suggest_command:'/island setup set buildArea '><green>[+]</green></click> Build Area Diameter: <yellow><build_area></yellow>
            <click:suggest_command:'/island setup toggle '><green>[+]</green></click> Default Permissions: <default_permissions>""");
        minimsg("admin.setup.help", """
            <gray>=-=</gray> <aqua><b>Sky Island World Setup Commands</b></aqua> <gray>=-=</gray>
            <gray>-</gray> Base Command: <yellow>/island setup <gold>...</gold></yellow>
            <gray>-</gray> <yellow>set worldName <gold><string></gold></yellow>: <red>(required)</red> World name
            <gray>-</gray> <yellow>set lobby <gold><location></gold></yellow>: <red>(required)</red> Fallback teleport location
            <gray>-</gray> <yellow>set worldBorder <gold><integer></gold></yellow>: Size of the world border
            <gray>-</gray> <yellow>set plot <gold><integer></gold></yellow>: Size of an island plot
            <gray>-</gray> <yellow>set buildArea <gold><integer></gold></yellow>: Size of the build area in a plot
            <gray>-</gray> <yellow>set maxIslands <gold><integer></gold></yellow>: Max number of islands allowed in a world
            <gray>-</gray> <yellow>toggle <gold><permission></gold></yellow>: Default visitor permissions
            <gray>-</gray> <yellow>info</yellow>: Display all information about the world
            <gray>-</gray> <yellow>create</yellow>: Attempt to create the world""");
        minimsg("admin.setup.create.worldNameNotSet", "World name is not set. You should run <click:suggest_command:'/island setup set name '><i><green>/island setup set name <gold>\\<worldName></gold></green></i></click>");
        minimsg("admin.setup.create.lobbyNotSet", "Lobby is not set. Run <click:suggest_command:'/island setup set lobby '><yellow>/island setup set lobby <gold>\\<location></gold></yellow></click>.");
        minimsg("admin.setup.create.invalidWorldName", "World name is not valid. You may only use lowercase letters, numbers, and underscores (i.e. overworld, sky_islands, nether2).");
        minimsg("admin.setup.create.success", "Successfully created a new sky island world: <yellow><world></yellow>");
        minimsg("admin.world.delete.success", "Successfully deleted sky island world");
        minimsg("admin.world.delete.errorDeletingFromDisk", "Encountered an error trying to delete the world folder of <yellow><world></yellow>:<newline><italic><error></italic><newline>Check the logs for more details.");
        minimsg("lobby.teleport", "Teleporting to lobby...");
        minimsg("admin.config.info", """
            <bold>[<gradient:blue:aqua>SkyIslands</gradient>]</bold> <aqua><b>Configuration Information</b></aqua>
            <gray>-</gray> Save Interval: <yellow><save_interval></yellow> minutes <light_purple><hover:show_text:'The number of minutes between island world saves.<newline>This is a fairly expensive routine, so don\\'t set it too low!<newline>Range: <yellow>[1, 120]</yellow>, Default: <yellow>10</yellow>'>[?]</hover></light_purple> <green><click:suggest_command:'/islandadmin config set saveInterval '><hover:show_text:'<i>Click to set</i>'>[+]</hover></click></green>
            <gray>-</gray> Default Max Islands: <yellow><default_max_islands></yellow> <light_purple><hover:show_text:'The default maximum number of islands when creating a new island world.<newline>Minimum: <yellow>1</yellow>, Default: <yellow>1,000,000</yellow>'>[?]</hover></light_purple> <green><hover:show_text:'<i>Click to set</i>'><click:suggest_command:'/islandadmin config set defaultMaxIslands '>[+]</click></hover></green>
            <gray>-</gray> Default World: <yellow><default_world></yellow> <light_purple><hover:show_text:'The island world to default to if a player creates a new island.<newline>If this is not set, the player must specify the world when creating an island.<newline>When creating an island world for the first time, this will be updated.<newline>Default: <red>NOT SET</red>'>[?]</hover></light_purple> <green><hover:show_text:'<i>Click to set</i>'><click:suggest_command:'/islandadmin config set defaultWorld '>[+]</click></hover></green> <red><hover:show_text:'<i>Click to unset</i>'><click:run_command:'/islandadmin config set defaultWorld'>[-]</click></hover></red>
            <gray>-</gray> Groups: <groups> <light_purple><hover:show_text:'Permission groups for island owners.<newline>The user requires the <yellow>skyislands.group.<gold><i>name</i></gold></yellow> permission to affect them.'>[?]</hover></light_purple> <green><hover:show_text:'<i>Click to add new group</i>'><click:suggest_command:'/islandadmin group create '>[+]</click></hover></green> <aqua><hover:show_text:'<i>Click to modify group</i>'><click:suggest_command:'/islandadmin group modify '>[*]</click></hover></aqua> <red><hover:show_text:'<i>Click to remove group</i>'><click:suggest_command:'/islandadmin group remove '>[-]</click></hover></red>""");
        minimsg("admin.config.set.success", "Configuration successfully updated.");
        minimsg("admin.group.list", "<gradient:blue:aqua>SkyIslands</gradient> Groups: <groups>");
        minimsg("admin.group.add.conflict", "A group already exists with that name.");
        minimsg("admin.group.add.success", "Group was successfully added.");
        minimsg("admin.group.edit.displayName.cannotBeEmpty", "Display name cannot be empty");
        minimsg("admin.group.edit.displayName.success", "Display name for <yellow><group></yellow> has been updated to <value>");
        minimsg("admin.group.edit.maxIslands.success", "Max islands for <yellow><group></yellow> has been updated to <value>");
        minimsg("admin.group.edit.maxMembers.success", "Max members for <yellow><group></yellow> has been updated to <value>");
        minimsg("admin.group.edit.maxVisitors.success", "Max visitors for <yellow><group></yellow> has been updated to <value>");
        minimsg("admin.group.delete.success", "Successfully deleted group <name>");
        minimsg("admin.reload", "[<gradient:blue:aqua>SkyIslands</gradient>] Reload complete");
        minimsg("admin.world.list", "<gradient:blue:aqua>SkyIslands</gradient> Worlds: <worlds>");
        minimsg("admin.world.info", """
            [<gradient:blue:aqua>SkyIslands</gradient>] World Information:
            - Key: <yellow><key></yellow>, UUID: <aqua><uuid></aqua>
            - Lobby: <lobby>
            - Islands: <yellow><island_count></yellow> / <aqua><max_islands></aqua>
            - Plot: <yellow><plot></yellow> chunks, Build Area: <yellow><build_area></yellow> chunks
            - Default Visitor Permissions: <default_permissions>
            - Structure: <yellow><structure></yellow> at <structure_offset>""");
        minimsg("admin.world.set.structureOffset", "Structure offset has been changed to <value>");
        minimsg("argument.buildLimitTooLarge", "Island build limit size cannot exceed the plot size");
        minimsg("argument.worldAlreadyExists", "That world already exists");
        minimsg("argument.invalidWorldName", "Invalid world name, must only contain lowercase letters, numbers, and/or underscores (_)");
        minimsg("argument.unknownEnumValue", "Unknown value, must be one of the following: <values>");
        minimsg("argument.skyIslandWorld.invalid", "Not a sky island world: <yellow><value></yellow>");
        minimsg("argument.islandGroup.unknown", "Unknown island group: <name>");
        minimsg("argument.generic.unknownOwner", "Unknown owner player: <name>");
        minimsg("argument.generic.ownerHasNoIslands", "Player <player> has no islands");
        minimsg("argument.generic.islandNotFound", "Island not found");
        minimsg("argument.teleport.unknownTarget", "Unknown target player: <name>");
        minimsg("argument.teleport.worldHasNoIslands", "World <yellow><world></yellow> has no islands");
        minimsg("argument.teleport.notEnoughInfo", "Requires at least a player or world name");
    }

}
