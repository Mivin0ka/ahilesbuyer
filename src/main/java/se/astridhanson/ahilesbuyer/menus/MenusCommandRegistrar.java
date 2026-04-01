/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.menus;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import se.astridhanson.ahilesbuyer.Main;

public class MenusCommandRegistrar
implements CommandExecutor {
    private final Main plugin;

    public MenusCommandRegistrar(Main plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] strings) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command is only for players.");
            return true;
        }
        Player player = (Player)sender;
        this.plugin.getMenusManager().getListMenu().forEach((key, menu) -> menu.getOpen_commands().forEach(item -> {
            if (item.equals(label)) {
                this.plugin.getMenusManager().openMenu(player, (String)key);
            }
        }));
        return false;
    }
}
