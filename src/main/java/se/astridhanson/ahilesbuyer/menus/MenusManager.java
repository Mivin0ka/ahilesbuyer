/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.menus;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.configurations.Config;
import se.astridhanson.ahilesbuyer.configurations.PriseItemLoader;
import se.astridhanson.ahilesbuyer.functions.BoostManager;
import se.astridhanson.ahilesbuyer.menus.ClickHandler;
import se.astridhanson.ahilesbuyer.menus.MenuButtons;
import se.astridhanson.ahilesbuyer.menus.Menus;
import se.astridhanson.ahilesbuyer.menus.SellZone;
import se.astridhanson.ahilesbuyer.tools.Hex;

public class MenusManager {
    private final Map<String, Menus> listMenus;
    private final BoostManager boostManager;
    private final SellZone sellZone;
    private final Main plugin;
    private final Config config;
    private final DecimalFormat df = new DecimalFormat("#.##");

    public MenusManager(Main plugin) {
        this.plugin = plugin;
        this.boostManager = plugin.getBoostManager();
        this.listMenus = plugin.getMenuLoader().listMenu;
        this.sellZone = plugin.getSellZone();
        this.config = plugin.getCfg();
    }

    public void menuCheck() {
        this.listMenus.forEach((key, vault) -> vault.getButtons().forEach(edit -> this.plugin.getLogger().info("Menu: " + key + " loaded")));
    }

    public void updateMenu(MenuButtons button, Inventory topInventory, String counts, Player player) {
        double price;
        if (button.isPotionButton()) {
            String potionKey = button.findPotionKey(this.plugin.getPotionPrices());
            PriseItemLoader.PotionData potionData = potionKey != null ? this.plugin.getPotionPrice(potionKey) : null;
            price = potionData != null ? potionData.price() : 0.0;
        } else {
            PriseItemLoader.ItemData itemData = this.plugin.getItemPrice(button.getMaterialButton().name());
            price = itemData != null ? itemData.price() : 0.0;
        }
        double price_with_coefficient = price * this.boostManager.getPlayerCoefficient(player);
        double coefficient = this.boostManager.getPlayerCoefficient(player);
        double score = this.boostManager.getCachedScores(player);
        String enabled = this.config.getAutoBuyEnable();
        String disabled = this.config.getAutoBuyDisable();
        String global_auto_sell_toggle_string = this.plugin.getAutoBuyManager().getPlayerData(this.plugin, player.getUniqueId()).isAutoBuyEnabled() ? enabled : disabled;
        List<String> autoBuyList = this.plugin.getAutoBuyManager().getPlayerData(this.plugin, player.getUniqueId()).getItems();
        List<String> autoBuyPotions = this.plugin.getAutoBuyManager().getPlayerData(this.plugin, player.getUniqueId()).getPotions();
        if (!button.getCommand().contains("[sell_zone]")) {
            boolean isStatusToggle = button.getCommand().contains("[AUTOBUY_STATUS_TOGGLE]");
            ItemStack itemStack;
            
            if (isStatusToggle) {
                // Для кнопки статуса автоскупки - берем существующий предмет из инвентаря
                ItemStack existingItem = topInventory.getItem(button.getSlotButton().intValue());
                if (existingItem != null && existingItem.getType() == button.getMaterialButton()) {
                    itemStack = existingItem.clone();
                } else {
                    itemStack = button.getItemStackofMaterial();
                }
            } else {
                itemStack = button.getItemStackofMaterial();
            }
            
            ItemMeta meta = itemStack.getItemMeta();
            if (meta != null) {
                boolean isInAutoBuy;
                if (button.getTitleButton() != null) {
                    meta.setDisplayName(this.setInsidePlaceholders(button.getTitleButton(), player, coefficient, score, counts, global_auto_sell_toggle_string));
                }
                boolean isSpecialButton = button.getCommand().contains("[AUTOBUY_ITEM_TOGGLE]") || button.getCommand().contains("[SELL_ALL]");
                if (!isSpecialButton && !isStatusToggle) {
                    meta.getPersistentDataContainer().set(ClickHandler.NAMESPACED_KEY, PersistentDataType.STRING, (String)"menu_button");
                }
                if (button.isPotionButton()) {
                    String potionKey = button.findPotionKey(this.plugin.getPotionPrices());
                    isInAutoBuy = autoBuyPotions != null && potionKey != null && autoBuyPotions.contains(potionKey);
                } else {
                    boolean bl = isInAutoBuy = autoBuyList != null && autoBuyList.contains(button.getMaterialButton().name());
                }
                if (button.isEnchanted() || isInAutoBuy && !meta.getPersistentDataContainer().has(ClickHandler.NAMESPACED_KEY, PersistentDataType.STRING)) {
                    meta.addEnchant(Enchantment.LUCK, 1, true);
                    meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
                } else if (isStatusToggle && this.plugin.getAutoBuyManager().getPlayerData(this.plugin, player.getUniqueId()).isAutoBuyEnabled()) {
                    meta.addEnchant(Enchantment.LUCK, 1, true);
                    meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
                }
                meta.setLore(this.setInsidePlaceholders(button.getLoreButton(), button, player, price, coefficient, score, counts, price_with_coefficient, autoBuyList, autoBuyPotions, global_auto_sell_toggle_string));
                itemStack.setItemMeta(meta);
            }
            topInventory.setItem(button.getSlotButton().intValue(), itemStack);
        }
    }

    public String setInsidePlaceholders(String strings, Player player, double coefficient, double score, String count, String global_auto_sell_toggle_string) {
        return Hex.hex(Hex.setPlaceholders((OfflinePlayer)player, strings.replace("%coefficient%", String.valueOf(coefficient)).replace("%score%", String.valueOf(score)).replace("%sell_pay%", String.valueOf(count)).replace("%global_auto_sell_toggle_state%", Hex.hex(global_auto_sell_toggle_string))));
    }

    public List<String> setInsidePlaceholders(List<String> strings, MenuButtons button, Player player, double price, double coefficient, double score, String count, double price_with_coefficient, List<String> autoBuyList, List<String> autoBuyPotions, String global_auto_sell_toggle_string) {
        boolean isInAutoBuy;
        if (button.isPotionButton()) {
            String potionKey = button.findPotionKey(this.plugin.getPotionPrices());
            isInAutoBuy = autoBuyPotions != null && potionKey != null && autoBuyPotions.contains(potionKey);
        } else {
            isInAutoBuy = autoBuyList != null && autoBuyList.contains(button.getMaterialButton().name());
        }
        String toggleState = Hex.hex(isInAutoBuy ? this.config.getAutoBuyEnable() : this.config.getAutoBuyDisable());
        return strings.stream().map(s -> s.replace("%price%", String.valueOf(this.df.format(price)))).map(s -> s.replace("%coefficient%", String.valueOf(coefficient))).map(s -> s.replace("%score%", String.valueOf(score))).map(s -> s.replace("%sell_pay%", String.valueOf(count))).map(s -> s.replace("%price_with_coefficient%", String.valueOf(this.df.format(price_with_coefficient)))).map(s -> s.replace("%auto_sell_toggle_state%", toggleState)).map(s -> s.replace("%global_auto_sell_toggle_state%", Hex.hex(global_auto_sell_toggle_string))).map(s -> Hex.hex(Hex.setPlaceholders((OfflinePlayer)player, s))).toList();
    }

    public void openMenu(Player player, String menuName) {
        Menus menu = this.listMenus.get(menuName);
        if (menu == null) {
            player.sendMessage("Menu not found!");
            return;
        }
        double coefficient = this.boostManager.getPlayerCoefficient(player);
        double score = this.boostManager.getCachedScores(player);
        String count = this.sellZone.getCountPlayerString(player.getUniqueId(), 0);
        String global_auto_sell_toggle_string = this.plugin.getAutoBuyManager().getPlayerData(this.plugin, player.getUniqueId()).isAutoBuyEnabled() ? this.config.getAutoBuyEnable() : this.config.getAutoBuyDisable();
        Inventory inventory = Bukkit.createInventory((InventoryHolder)menu, (int)menu.getSize(), (String)this.setInsidePlaceholders(menu.getTitle(), player, coefficient, score, count, global_auto_sell_toggle_string));
        for (MenuButtons btn : menu.getButtons()) {
            ArrayList<ItemStack> itemStacks = new ArrayList<ItemStack>();
            this.sellZone.checkItem(itemStacks, this.plugin.getItemPrice(), player);
            this.updateMenu(btn, inventory, count, player);
        }
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> player.openInventory(inventory), 3L);
    }

    public Map<String, Menus> getListMenu() {
        return this.listMenus;
    }
}
