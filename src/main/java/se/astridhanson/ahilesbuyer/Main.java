/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.Generated;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import se.astridhanson.ahilesbuyer.commands.PluginCommands;
import se.astridhanson.ahilesbuyer.configurations.Config;
import se.astridhanson.ahilesbuyer.configurations.MenuLoader;
import se.astridhanson.ahilesbuyer.configurations.PriceItemCfg;
import se.astridhanson.ahilesbuyer.configurations.PriseItemLoader;
import se.astridhanson.ahilesbuyer.functions.AutoBuyManager;
import se.astridhanson.ahilesbuyer.functions.BoostManager;
import se.astridhanson.ahilesbuyer.listeners.DataLoader;
import se.astridhanson.ahilesbuyer.menus.ClickHandler;
import se.astridhanson.ahilesbuyer.menus.Menus;
import se.astridhanson.ahilesbuyer.menus.MenusCommandRegistrar;
import se.astridhanson.ahilesbuyer.menus.MenusManager;
import se.astridhanson.ahilesbuyer.menus.SellZone;
import se.astridhanson.ahilesbuyer.menus.actions.Actions;
import se.astridhanson.ahilesbuyer.tools.Database;
import se.astridhanson.ahilesbuyer.tools.Logger;
import se.astridhanson.ahilesbuyer.tools.PlaceholderExpansion;

public final class Main extends JavaPlugin {
    private Database database;
    private MenusManager menusManager;
    private BoostManager boostManager;
    private SellZone sellZone;
    private MenuLoader menuLoader;
    private Map<String, PriseItemLoader.ItemData> itemPrice;
    private Map<String, PriseItemLoader.PotionData> potionPrices = new HashMap<String, PriseItemLoader.PotionData>();
    private PriseItemLoader priseItemLoader;
    private AutoBuyManager autoBuyManager;
    private Actions actions;
    private Economy economy;
    private PlaceholderExpansion placeholderExpansion;
    private final Config cfg = new Config(this);
    private PriceItemCfg priceItemCfg;

    public void onEnable() {
        // Telegram advertisement banner
        this.getLogger().info("=========================================");
        this.getLogger().info("AhilesBuyer - Plugin enabled successfully!");
        this.getLogger().info("Author: @astridhanson");
        this.getLogger().info("Telegram channel: @ahilesgroup");
        this.getLogger().info("=========================================");
        
        this.priceItemCfg = new PriceItemCfg();
        this.priceItemCfg.loadYamlFile((Plugin)this);
        FileConfiguration configFile = this.cfg.getFile(this.getDataFolder().getAbsolutePath(), "config.yml");
        this.cfg.load(configFile);
        this.boostManager = new BoostManager(this);
        this.sellZone = new SellZone(this);
        this.menuLoader = new MenuLoader(this);
        this.menuLoader.loadMenus(this.getDataFolder());
        this.menusManager = new MenusManager(this);
        this.menusManager.menuCheck();
        this.database = new Database(this);
        this.database.initDatabase();
        this.autoBuyManager = new AutoBuyManager(this);
        this.autoBuyManager.startAutoBuy();
        this.actions = new Actions(this);
        this.priseItemLoader = new PriseItemLoader(this);
        File itemFile = new File(this.getDataFolder(), this.cfg.getPriceItemFile());
        this.itemPrice = this.priseItemLoader.loadItemValuesFromFile(itemFile);
        this.setupEconomy();
        this.createCommand();
        this.getServer().getPluginManager().registerEvents((Listener)new DataLoader(this), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new ClickHandler(this), (Plugin)this);
        this.getCommand("ahilesbuyer").setExecutor((CommandExecutor)new PluginCommands(this));
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.autoBuyManager.loadPlayerData(player.getUniqueId());
            this.boostManager.loadPlayersScores(player.getUniqueId());
        }
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            this.placeholderExpansion = new PlaceholderExpansion(this);
            this.placeholderExpansion.register();
        } else {
            this.getLogger().warning("PlaceholderAPI not found! Some features may be unavailable.");
        }
        Logger.success("Plugin is ready to work!");
    }

    public void createCommand() {
        ArrayList<String> commandNames = new ArrayList<String>();
        Map<String, Menus> listMenu = this.menuLoader.getListMenu();
        listMenu.forEach((key, item) -> commandNames.addAll(item.getOpen_commands()));
        for (String commandName : commandNames) {
            this.registerCommand(commandName, new MenusCommandRegistrar(this));
        }
    }

    private void registerCommand(String commandName, final CommandExecutor executor) {
        try {
            Field commandMapField = this.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            CommandMap commandMap = (CommandMap)commandMapField.get(this.getServer());
            BukkitCommand command = new BukkitCommand(commandName){
                final /* synthetic */ Main this$0;
                {
                    this.this$0 = Main.this;
                }

                public boolean execute(CommandSender sender, String label, String[] args) {
                    return executor.onCommand(sender, (Command)this, label, args);
                }
            };
            command.setAliases(Collections.emptyList());
            commandMap.register(this.getDescription().getName(), (Command)command);
        }
        catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
    }

    public void setupEconomy() {
        RegisteredServiceProvider registeredServiceProvider = this.getServer().getServicesManager().getRegistration(Economy.class);
        if (registeredServiceProvider == null) {
            return;
        }
        this.economy = (Economy)registeredServiceProvider.getProvider();
    }

    public PriseItemLoader.ItemData getItemPrice(String material) {
        return this.itemPrice.get(material);
    }

    public PriseItemLoader.PotionData getPotionPrice(String potionType) {
        return this.potionPrices.get(potionType);
    }

    public void onDisable() {
        if (this.placeholderExpansion != null) {
            this.placeholderExpansion.unregister();
        }
        for (UUID uuid : this.boostManager.getCachedScores().keySet()) {
            this.boostManager.savePlayerScoresSync(uuid);
        }
        try {
            this.database.getDbExecutor().shutdown();
            if (!this.database.getDbExecutor().awaitTermination(5L, TimeUnit.SECONDS)) {
                this.database.getDbExecutor().shutdownNow();
            }
            if (this.database.getConnection() != null && !this.database.getConnection().isClosed()) {
                this.database.getConnection().close();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        this.getLogger().info("[AhilesBuyer] Plugin disabled.");
    }

    @Generated
    public Database getDatabase() {
        return this.database;
    }

    @Generated
    public MenusManager getMenusManager() {
        return this.menusManager;
    }

    @Generated
    public BoostManager getBoostManager() {
        return this.boostManager;
    }

    @Generated
    public SellZone getSellZone() {
        return this.sellZone;
    }

    @Generated
    public MenuLoader getMenuLoader() {
        return this.menuLoader;
    }

    @Generated
    public Map<String, PriseItemLoader.ItemData> getItemPrice() {
        return this.itemPrice;
    }

    @Generated
    public Map<String, PriseItemLoader.PotionData> getPotionPrices() {
        return this.potionPrices;
    }

    @Generated
    public PriseItemLoader getPriseItemLoader() {
        return this.priseItemLoader;
    }

    @Generated
    public AutoBuyManager getAutoBuyManager() {
        return this.autoBuyManager;
    }

    @Generated
    public Actions getActions() {
        return this.actions;
    }

    @Generated
    public Economy getEconomy() {
        return this.economy;
    }

    @Generated
    public PlaceholderExpansion getPlaceholderExpansion() {
        return this.placeholderExpansion;
    }

    @Generated
    public Config getCfg() {
        return this.cfg;
    }

    @Generated
    public PriceItemCfg getPriceItemCfg() {
        return this.priceItemCfg;
    }

    @Generated
    public void setItemPrice(Map<String, PriseItemLoader.ItemData> itemPrice) {
        this.itemPrice = itemPrice;
    }

    @Generated
    public void setPotionPrices(Map<String, PriseItemLoader.PotionData> potionPrices) {
        this.potionPrices = potionPrices;
    }
}
