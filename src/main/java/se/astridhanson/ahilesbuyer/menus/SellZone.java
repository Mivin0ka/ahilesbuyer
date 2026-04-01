/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.menus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.configurations.Config;
import se.astridhanson.ahilesbuyer.configurations.PriseItemLoader;
import se.astridhanson.ahilesbuyer.functions.BoostManager;

public class SellZone {
    private final BoostManager boostManager;
    private final Main plugin;
    private final Config config;
    private final Map<UUID, Double> countPlayer = new HashMap<UUID, Double>();

    public SellZone(Main plugin) {
        this.plugin = plugin;
        this.boostManager = plugin.getBoostManager();
        this.config = plugin.getCfg();
    }

    public void checkItem(List<ItemStack> itemStacks, Map<String, PriseItemLoader.ItemData> prise, Player player) {
        this.countPlayer.put(player.getUniqueId(), 0.0);
        HashMap materialPrise = new HashMap();
        prise.forEach((key, vault) -> {
            block2: {
                try {
                    Material material = Material.valueOf((String)key.toUpperCase());
                    materialPrise.put(material, vault.price() * this.boostManager.getPlayerCoefficient(player));
                }
                catch (IllegalArgumentException e) {
                    if (!this.config.isDebug()) break block2;
                    Bukkit.getLogger().warning("[SellZone] Unknown material: " + key);
                }
            }
        });
        if (this.config.isDebug()) {
            itemStacks.forEach(item -> this.plugin.getLogger().info(String.valueOf(item.getType()) + " : " + item.getAmount()));
        }
        double sum = 0.0;
        double coefficient = this.boostManager.getPlayerCoefficient(player);
        for (ItemStack itemStack : itemStacks) {
            Map.Entry<String, PriseItemLoader.PotionData> potionMatch = PriseItemLoader.matchPotion(itemStack, this.plugin.getPotionPrices());
            if (potionMatch != null) {
                sum += potionMatch.getValue().price() * coefficient * (double)itemStack.getAmount();
                continue;
            }
            Double price = (Double)materialPrise.get(itemStack.getType());
            if (price == null) continue;
            sum += price * (double)itemStack.getAmount();
        }
        this.countPlayer.put(player.getUniqueId(), sum);
    }

    public String getCountPlayerString(UUID uuid, Integer residue) {
        Double value = this.countPlayer.get(uuid);
        if (value == null) {
            return "0";
        }
        BigDecimal bd = new BigDecimal(value);
        bd = bd.setScale((int)residue, RoundingMode.DOWN);
        return bd.toPlainString();
    }

    @Generated
    public Map<UUID, Double> getCountPlayer() {
        return this.countPlayer;
    }
}
