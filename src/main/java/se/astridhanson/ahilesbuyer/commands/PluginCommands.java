/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.commands;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.configurations.MenuLoader;
import se.astridhanson.ahilesbuyer.functions.AutoBuyManager;
import se.astridhanson.ahilesbuyer.functions.BoostManager;
import se.astridhanson.ahilesbuyer.menus.MenusManager;
import se.astridhanson.ahilesbuyer.tools.Hex;

public class PluginCommands
implements CommandExecutor,
TabCompleter {
    private final Main plugin;
    private final MenusManager menusManager;
    private final AutoBuyManager autoBuyManager;
    private final BoostManager boostManager;
    private final MenuLoader menuLoader;
    private final DecimalFormat df = new DecimalFormat("#.##");

    public PluginCommands(Main plugin) {
        this.plugin = plugin;
        this.menusManager = plugin.getMenusManager();
        this.autoBuyManager = plugin.getAutoBuyManager();
        this.boostManager = plugin.getBoostManager();
        this.menuLoader = plugin.getMenuLoader();
    }

    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String s, @NotNull String[] args) {
        if (!sender.hasPermission("ahilesbuyer.admin")) {
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(Hex.hex("&b/abuyer reload"));
            sender.sendMessage(Hex.hex("&b/abuyer open <id> <player>"));
            sender.sendMessage(Hex.hex("&b/abuyer score give <player> <amount>"));
            sender.sendMessage(Hex.hex("&b/abuyer score take <player> <amount>"));
            sender.sendMessage(Hex.hex("&b/abuyer score set <player> <amount>"));
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            if (this.plugin.getDatabase() != null) {
                for (UUID uuid : this.boostManager.getCachedScores().keySet()) {
                    this.boostManager.savePlayerScoresSync(uuid);
                }
                try {
                    this.plugin.getDatabase().getDbExecutor().shutdown();
                    if (!this.plugin.getDatabase().getDbExecutor().awaitTermination(5L, TimeUnit.SECONDS)) {
                        this.plugin.getDatabase().getDbExecutor().shutdownNow();
                    }
                    this.plugin.getDatabase().restartExecutor();
                    this.plugin.getDatabase().initDatabase();
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
            }
            FileConfiguration configFile = this.plugin.getCfg().getFile(String.valueOf(this.plugin.getDataFolder()), "config.yml");
            this.plugin.getCfg().load(configFile);
            this.plugin.getPriceItemCfg().reloadCfg((Plugin)this.plugin);
            File itemFile = new File(this.plugin.getDataFolder(), this.plugin.getCfg().getPriceItemFile());
            this.plugin.setItemPrice(this.plugin.getPriseItemLoader().loadItemValuesFromFile(itemFile));
            this.plugin.getMenuLoader().loadMenus(this.plugin.getDataFolder());
            for (Player player : Bukkit.getOnlinePlayers()) {
                this.autoBuyManager.loadPlayerData(player.getUniqueId());
                this.boostManager.loadPlayersScores(player.getUniqueId());
            }
            this.plugin.createCommand();
            this.plugin.setupEconomy();
            if (sender instanceof Player) {
                Player player = (Player)sender;
                player.sendMessage(Hex.hex("&aReloaded successfully."));
            } else {
                sender.sendMessage("Reloaded successfully.");
            }
            return true;
        }
        if (args[0].equalsIgnoreCase("score")) {
            if (args.length < 4) {
                sender.sendMessage(Hex.hex("&b/abuyer score give <player> <amount>"));
                sender.sendMessage(Hex.hex("&b/abuyer score take <player> <amount>"));
                sender.sendMessage(Hex.hex("&b/abuyer score set <player> <amount>"));
                return true;
            }
            if (args[1].equalsIgnoreCase("give")) {
                Player player = Bukkit.getOfflinePlayer((String)args[2]).getPlayer();
                if (player != null) {
                    this.boostManager.addPlayerScores(player, Double.parseDouble(this.df.format(Double.parseDouble(args[3]))));
                    sender.sendMessage(Hex.hex("&b&lAhilesBuyer &7> &aSuccessfully given. &fCurrent boost of player " + player.getName() + " is x" + this.boostManager.getPlayerCoefficient(player)));
                } else {
                    sender.sendMessage(Hex.hex("&b&lAhilesBuyer &7> &cPlayer not found."));
                }
                return true;
            }
            if (args[1].equalsIgnoreCase("take")) {
                Player player = Bukkit.getOfflinePlayer((String)args[2]).getPlayer();
                if (player != null) {
                    this.boostManager.removePlayerScores(player, Double.parseDouble(this.df.format(Double.parseDouble(args[3]))));
                    sender.sendMessage(Hex.hex("&b&lAhilesBuyer &7> &aSuccessfully taken. &fCurrent boost of player " + player.getName() + " is x" + this.boostManager.getPlayerCoefficient(player)));
                } else {
                    sender.sendMessage(Hex.hex("&b&lAhilesBuyer &7> &cPlayer not found."));
                }
                return true;
            }
            if (args[1].equalsIgnoreCase("set")) {
                Player player = Bukkit.getOfflinePlayer((String)args[2]).getPlayer();
                if (player != null) {
                    this.boostManager.setPlayerScores(player, Double.parseDouble(this.df.format(Double.parseDouble(args[3]))));
                    sender.sendMessage(Hex.hex("&b&lAhilesBuyer &7> &aSuccessfully set. &fCurrent boost of player " + player.getName() + " is x" + this.boostManager.getPlayerCoefficient(player)));
                } else {
                    sender.sendMessage(Hex.hex("&b&lAhilesBuyer &7> &cPlayer not found."));
                }
                return true;
            }
            return true;
        }
        if (args[0].equalsIgnoreCase("open")) {
            if (args.length == 2) {
                if (sender instanceof Player) {
                    Player player = (Player)sender;
                    this.menusManager.openMenu(player, args[1]);
                } else {
                    sender.sendMessage("This command is only for players.");
                }
            } else if (args.length > 2) {
                Player player = Bukkit.getPlayer((String)args[2]);
                if (player != null) {
                    this.menusManager.openMenu(player, args[1]);
                } else if (sender instanceof Player) {
                    Player p = (Player)sender;
                    p.sendMessage(Hex.hex("&b&lAhilesBuyer &7> &cPlayer not found."));
                } else {
                    sender.sendMessage("[AhilesBuyer] > Player not found.");
                }
            } else if (sender instanceof Player) {
                Player player = (Player)sender;
                player.sendMessage(Hex.hex("&b&lAhilesBuyer &7> &fUsage &b/" + cmd.getName() + " open <id> <player>"));
            } else {
                sender.sendMessage("[AhilesBuyer] > Usage /" + cmd.getName() + " open <id> <player>");
            }
        }
        return true;
    }

    @Nullable
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        ArrayList<String> completions = new ArrayList<String>();
        if (sender instanceof Player) {
            Player player = (Player)sender;
            if (args.length == 1) {
                completions.add("open");
                completions.add("score");
                completions.add("reload");
            }
            if (args.length == 2 && args[0].equalsIgnoreCase("open") && player.hasPermission("ahilesbuyer.admin")) {
                return this.menuLoader.getListMenu().keySet().stream().filter(menuId -> menuId.toLowerCase().startsWith(args[1].toLowerCase())).collect(Collectors.toList());
            }
            if (args.length == 2 && args[0].equalsIgnoreCase("score") && player.hasPermission("ahilesbuyer.admin")) {
                completions.add("take");
                completions.add("give");
                completions.add("set");
            }
        }
        return completions;
    }
}
