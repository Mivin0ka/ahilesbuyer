/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.functions;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.configurations.Config;
import se.astridhanson.ahilesbuyer.configurations.PriseItemLoader;
import se.astridhanson.ahilesbuyer.functions.AutoBuy;
import se.astridhanson.ahilesbuyer.functions.BoostManager;
import se.astridhanson.ahilesbuyer.menus.ClickHandler;

public class AutoBuyManager {
    private static final Map<UUID, AutoBuy> players = new ConcurrentHashMap<UUID, AutoBuy>();
    private final java.text.DecimalFormat df = new java.text.DecimalFormat("#.##");
    private final Main plugin;
    private final Config config;
    private final BoostManager boostManager;

    public AutoBuy getPlayerData(Main plugin, UUID uuid) {
        return players.computeIfAbsent(uuid, id -> new AutoBuy((UUID)id, plugin));
    }

    public AutoBuyManager(Main plugin) {
        this.plugin = plugin;
        this.boostManager = plugin.getBoostManager();
        this.config = plugin.getCfg();
    }

    public void loadPlayerData(UUID uuid) {
        Bukkit.getScheduler().runTaskAsynchronously((Plugin)this.plugin, () -> {
            AutoBuy data = new AutoBuy(uuid, this.plugin);
            data.loadFromDatabase(() -> {
                players.put(uuid, data);
                this.log("AutoBuy data loaded for " + String.valueOf(uuid));
            });
        });
    }

    public void unloadPlayerData(UUID uuid) {
        players.remove(uuid);
    }

    private void log(String msg) {
        if (this.config.isDebug()) {
            Bukkit.getLogger().info(msg);
        }
    }

    public void startAutoBuy() {
        Bukkit.getScheduler().runTaskTimerAsynchronously((Plugin)this.plugin, () -> {
            int delay = 0;
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!this.getPlayerData(this.plugin, player.getUniqueId()).isAutoBuyEnabled()) continue;
                Bukkit.getScheduler().runTaskLaterAsynchronously((Plugin)this.plugin, () -> this.checkForItems(player), (long)delay);
                delay += 2;
            }
        }, 0L, (long)this.config.getAutoBuyDelay());
    }

    private void checkForItems(Player player) {
        boolean hasPotions;
        List<String> disabled_worlds = this.config.getAutoBuyDisabledWorlds();
        if (!disabled_worlds.isEmpty()) {
            for (String disabled_world : disabled_worlds) {
                World world = player.getWorld();
                if (!world.equals((Object)Bukkit.getWorld((String)disabled_world))) continue;
                return;
            }
        }
        AutoBuy playerData = this.getPlayerData(this.plugin, player.getUniqueId());
        List<String> autoBuyList = playerData.getItems();
        List<String> autoBuyPotions = playerData.getPotions();
        boolean hasItems = autoBuyList != null && !autoBuyList.isEmpty();
        boolean bl = hasPotions = autoBuyPotions != null && !autoBuyPotions.isEmpty();
        if (!hasItems && !hasPotions) {
            return;
        }
        double sumCount = 0.0;
        int totalScores = 0;
        ItemStack air = new ItemStack(Material.AIR);
        for (ItemStack item : player.getInventory().getContents()) {
            PriseItemLoader.ItemData itemData;
            PriseItemLoader.PotionData pd;
            Map.Entry<String, PriseItemLoader.PotionData> potionMatch;
            if (item == null || !ClickHandler.isIsRegularItem(item)) continue;
            double price = 0.0;
            int scores = 0;
            boolean matched = false;
            if (hasPotions && PriseItemLoader.isPotionMaterial(item.getType()) && (potionMatch = PriseItemLoader.matchPotion(item, this.plugin.getPotionPrices())) != null && autoBuyPotions.contains(potionMatch.getKey()) && (pd = potionMatch.getValue()).price() > 0.0) {
                price = pd.price();
                scores = pd.addScores();
                matched = true;
            }
            if (!matched && hasItems && autoBuyList.contains(item.getType().name()) && (itemData = this.plugin.getItemPrice(item.getType().name())) != null && itemData.price() > 0.0) {
                price = itemData.price();
                scores = itemData.addScores();
                matched = true;
            }
            if (!matched) continue;
            double totalPrice = price * (double)item.getAmount();
            this.plugin.getEconomy().depositPlayer((OfflinePlayer)player, sumCount += totalPrice * this.boostManager.getPlayerCoefficient(player));
            totalScores += scores * item.getAmount();
            if (player.getEquipment().getItemInOffHand() != null && player.getEquipment().getItemInOffHand().equals((Object)item)) {
                player.getEquipment().setItemInOffHand(air);
            }
            if (player.getEquipment().getHelmet() != null && player.getEquipment().getHelmet().equals((Object)item)) {
                player.getEquipment().setHelmet(air);
            }
            if (player.getEquipment().getChestplate() != null && player.getEquipment().getChestplate().equals((Object)item)) {
                player.getEquipment().setChestplate(air);
            }
            if (player.getEquipment().getLeggings() != null && player.getEquipment().getLeggings().equals((Object)item)) {
                player.getEquipment().setLeggings(air);
            }
            if (player.getEquipment().getBoots() != null && player.getEquipment().getBoots().equals((Object)item)) {
                player.getEquipment().setBoots(air);
            }
            player.getInventory().removeItem(new ItemStack[]{item});
        }
        if (sumCount > 0.0) {
            for (String cmd : this.config.getAutoBuyActions()) {
                String cmdReplaced = cmd.replace("%sell_pay%", String.valueOf(this.df.format(sumCount))).replace("%sell_score%", String.valueOf(totalScores));
                cmdReplaced = PlaceholderAPI.setPlaceholders((Player)player, (String)cmdReplaced);
                this.plugin.getActions().execute(player, cmdReplaced);
            }
        }
        if (totalScores > 0) {
            this.boostManager.addPlayerScores(player, totalScores);
        }
    }
}
