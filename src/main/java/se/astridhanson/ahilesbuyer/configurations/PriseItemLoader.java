/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.configurations;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import se.astridhanson.ahilesbuyer.Main;

public class PriseItemLoader {
    private final Main plugin;

    public PriseItemLoader(Main plugin) {
        this.plugin = plugin;
    }

    public Map<String, ItemData> loadItemValuesFromFile(File file) {
        HashMap<String, ItemData> itemValues = new HashMap<String, ItemData>();
        if (!file.exists()) {
            this.plugin.getLogger().warning("File " + file.getName() + " not found!");
            return itemValues;
        }
        YamlConfiguration fileConfig = YamlConfiguration.loadConfiguration((File)file);
        for (String key : fileConfig.getKeys(false)) {
            if (key.equalsIgnoreCase("POTIONS")) continue;
            double price = fileConfig.getDouble(key + ".price", 0.0);
            int addScores = fileConfig.getInt(key + ".add-scores", 0);
            itemValues.put(key, new ItemData(price, addScores));
        }
        if (fileConfig.contains("POTIONS")) {
            ConfigurationSection potionSection = fileConfig.getConfigurationSection("POTIONS");
            for (String potionKey : potionSection.getKeys(false)) {
                ConfigurationSection section = potionSection.getConfigurationSection(potionKey);
                String type = section.getString("type", potionKey).toUpperCase();
                int amplifier = section.getInt("amplifier", 0);
                double price = section.getDouble("price", 0.0);
                int addScores = section.getInt("add-scores", 0);
                this.plugin.getPotionPrices().put(potionKey.toUpperCase(), new PotionData(type, amplifier, price, addScores));
            }
        }
        return itemValues;
    }

    public static boolean isPotionMaterial(Material material) {
        return material == Material.POTION || material == Material.SPLASH_POTION || material == Material.LINGERING_POTION || material == Material.TIPPED_ARROW;
    }

    public static Map.Entry<String, PotionData> matchPotion(ItemStack item, Map<String, PotionData> potionPrices) {
        if (item == null || !PriseItemLoader.isPotionMaterial(item.getType())) {
            return null;
        }
        if (potionPrices == null || potionPrices.isEmpty()) {
            return null;
        }
        ItemMeta itemMeta = item.getItemMeta();
        if (!(itemMeta instanceof PotionMeta)) {
            return null;
        }
        PotionMeta potionMeta = (PotionMeta)itemMeta;
        org.bukkit.potion.PotionData basePotionData = potionMeta.getBasePotionData();
        String typeName = basePotionData.getType().name();
        int amplifier = basePotionData.isUpgraded() ? 1 : 0;
        for (Map.Entry<String, PotionData> entry : potionPrices.entrySet()) {
            if (!entry.getValue().type().equalsIgnoreCase(typeName) || entry.getValue().amplifier() != amplifier) continue;
            return entry;
        }
        return null;
    }

    public static class ItemData {
        private final double price;
        private final int addScores;

        public ItemData(double price, int addScores) {
            this.price = price;
            this.addScores = addScores;
        }

        public double price() {
            return price;
        }

        public int addScores() {
            return addScores;
        }
    }

    public static class PotionData {
        private final String type;
        private final int amplifier;
        private final double price;
        private final int addScores;

        public PotionData(String type, int amplifier, double price, int addScores) {
            this.type = type;
            this.amplifier = amplifier;
            this.price = price;
            this.addScores = addScores;
        }

        public String type() {
            return type;
        }

        public int amplifier() {
            return amplifier;
        }

        public double price() {
            return price;
        }

        public int addScores() {
            return addScores;
        }
    }
}
