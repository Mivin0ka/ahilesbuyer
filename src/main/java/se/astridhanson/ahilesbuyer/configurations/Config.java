/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.configurations;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.functions.Boost;

public class Config {
    private boolean mysql;
    private String mysqlHost;
    private int mysqlPort;
    private String mysqlDatabase;
    private String mysqlUsername;
    private String mysqlPassword;
    private boolean debug;
    private String priceItemFile;
    private final Map<String, String> menus = new HashMap<String, String>();
    private int autoBuyDelay;
    private List<String> autoBuyActions;
    private List<String> autoBuyDisabledWorlds;
    private String autoBuyEnable;
    private String autoBuyDisable;
    private int scores;
    private double coefficient;
    private int maxCoefficient;
    private int defaultCoefficient;
    private boolean boosters_except_legal_coefficient;
    private final Map<String, Boost> boosts = new HashMap<String, Boost>();
    private String sellMsg;
    private String noItemsMsg;
    private final Main plugin;

    public Config(Main plugin) {
        this.plugin = plugin;
    }

    public void load(FileConfiguration configuration) {
        if (configuration.getConfigurationSection("mysql") != null) {
            this.mysql = configuration.getBoolean("mysql.enabled", false);
            this.mysqlHost = configuration.getString("mysql.host", "localhost");
            this.mysqlPort = configuration.getInt("mysql.port", 3306);
            this.mysqlDatabase = configuration.getString("mysql.database", "ahilesbuyer");
            this.mysqlUsername = configuration.getString("mysql.username", "root");
            this.mysqlPassword = configuration.getString("mysql.password", "");
        }
        this.debug = configuration.getBoolean("debug", false);
        this.priceItemFile = configuration.getString("priceItem.path", "priceItem.yml");
        for (String id : configuration.getConfigurationSection("menu").getKeys(false)) {
            String path = configuration.getString("menu." + id + ".path");
            this.menus.put(id, path);
        }
        if (configuration.getConfigurationSection("autobuy") != null) {
            this.autoBuyDelay = configuration.getInt("autobuy.delay", 60);
            this.autoBuyActions = configuration.getStringList("autobuy.actions");
            this.autoBuyDisabledWorlds = configuration.getStringList("autobuy.disabled-worlds");
            this.autoBuyEnable = configuration.getString("autobuy.status.enable", "&aEnabled");
            this.autoBuyDisable = configuration.getString("autobuy.status.disable", "&cDisabled");
        }
        this.scores = configuration.getInt("score-to-multiplier-ratio.scores", 100);
        this.coefficient = configuration.getDouble("score-to-multiplier-ratio.coefficient", 0.01);
        this.maxCoefficient = configuration.getInt("max-legal-coefficient", 3);
        this.defaultCoefficient = configuration.getInt("default-coefficient", 1);
        this.boosters_except_legal_coefficient = configuration.getBoolean("boosters_except_legal_coefficient", false);
        this.sellMsg = configuration.getString("messages.sell");
        this.noItemsMsg = configuration.getString("messages.noItems");
        this.loadBoosts(configuration);
    }

    public void loadBoosts(FileConfiguration configuration) {
        this.boosts.clear();
        ConfigurationSection boosterSection = configuration.getConfigurationSection("booster");
        if (boosterSection != null) {
            for (String key : boosterSection.getKeys(false)) {
                String permission = boosterSection.getString(key + ".permission");
                double coefficient = boosterSection.getDouble(key + ".external-coefficient", 0.0);
                this.boosts.put(key, new Boost(key, permission, coefficient));
            }
        }
    }

    public FileConfiguration getFile(String path, String fileName) {
        File file = new File(path, fileName);
        if (!file.exists()) {
            this.plugin.saveResource(fileName, false);
        }
        return YamlConfiguration.loadConfiguration((File)file);
    }

    public void save(String path, FileConfiguration config, String fileName) {
        try {
            config.save(new File(path, fileName));
        }
        catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @Generated
    public boolean isMysql() {
        return this.mysql;
    }

    @Generated
    public String getMysqlHost() {
        return this.mysqlHost;
    }

    @Generated
    public int getMysqlPort() {
        return this.mysqlPort;
    }

    @Generated
    public String getMysqlDatabase() {
        return this.mysqlDatabase;
    }

    @Generated
    public String getMysqlUsername() {
        return this.mysqlUsername;
    }

    @Generated
    public String getMysqlPassword() {
        return this.mysqlPassword;
    }

    @Generated
    public boolean isDebug() {
        return this.debug;
    }

    @Generated
    public String getPriceItemFile() {
        return this.priceItemFile;
    }

    @Generated
    public Map<String, String> getMenus() {
        return this.menus;
    }

    @Generated
    public int getAutoBuyDelay() {
        return this.autoBuyDelay;
    }

    @Generated
    public List<String> getAutoBuyActions() {
        return this.autoBuyActions;
    }

    @Generated
    public List<String> getAutoBuyDisabledWorlds() {
        return this.autoBuyDisabledWorlds;
    }

    @Generated
    public String getAutoBuyEnable() {
        return this.autoBuyEnable;
    }

    @Generated
    public String getAutoBuyDisable() {
        return this.autoBuyDisable;
    }

    @Generated
    public int getScores() {
        return this.scores;
    }

    @Generated
    public double getCoefficient() {
        return this.coefficient;
    }

    @Generated
    public int getMaxCoefficient() {
        return this.maxCoefficient;
    }

    @Generated
    public int getDefaultCoefficient() {
        return this.defaultCoefficient;
    }

    @Generated
    public boolean isBoosters_except_legal_coefficient() {
        return this.boosters_except_legal_coefficient;
    }

    @Generated
    public Map<String, Boost> getBoosts() {
        return this.boosts;
    }

    @Generated
    public String getSellMsg() {
        return this.sellMsg;
    }

    @Generated
    public String getNoItemsMsg() {
        return this.noItemsMsg;
    }

    @Generated
    public Main getPlugin() {
        return this.plugin;
    }
}
