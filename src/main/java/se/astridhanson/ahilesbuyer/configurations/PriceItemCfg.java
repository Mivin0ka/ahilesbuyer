/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.configurations;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

public class PriceItemCfg {
    private static FileConfiguration config;
    private static File file;

    public void loadYamlFile(Plugin plugin) {
        file = new File(plugin.getDataFolder(), "priceItem.yml");
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            plugin.saveResource("priceItem.yml", true);
        }
        config = YamlConfiguration.loadConfiguration((File)file);
    }

    public static FileConfiguration priseItem() {
        return config;
    }

    public void reloadCfg(Plugin plugin) {
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            plugin.saveResource("priceItem.yml", true);
        }
        try {
            config.load(file);
            Bukkit.getConsoleSender().sendMessage("Configuration reloaded! (priceItem.yml)");
        }
        catch (IOException | InvalidConfigurationException e) {
            Bukkit.getConsoleSender().sendMessage("Failed to reload configuration! (priceItem.yml)");
        }
    }

    public void saveCfg(Plugin plugin) {
        try {
            File file = new File(plugin.getDataFolder(), "priceItem.yml");
            config.save(file);
        }
        catch (IOException e) {
            Bukkit.getLogger().log(Level.SEVERE, "Failed to save file priceItem.yml", e);
        }
    }
}
