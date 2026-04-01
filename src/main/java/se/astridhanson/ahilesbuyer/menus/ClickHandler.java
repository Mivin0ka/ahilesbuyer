/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.menus;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.configurations.Config;
import se.astridhanson.ahilesbuyer.configurations.PriseItemLoader;
import se.astridhanson.ahilesbuyer.functions.AutoBuy;
import se.astridhanson.ahilesbuyer.functions.AutoBuyManager;
import se.astridhanson.ahilesbuyer.functions.BoostManager;
import se.astridhanson.ahilesbuyer.menus.MenuButtons;
import se.astridhanson.ahilesbuyer.menus.Menus;
import se.astridhanson.ahilesbuyer.menus.MenusManager;
import se.astridhanson.ahilesbuyer.menus.SellZone;
import se.astridhanson.ahilesbuyer.tools.Hex;

public class ClickHandler
implements Listener {
    private final Main plugin;
    private final SellZone sellZone;
    private final MenusManager menusManager;
    private final BoostManager boostManager;
    private final AutoBuyManager autoBuyManager;
    private final Config config;
    private final DecimalFormat df = new DecimalFormat("#.##");
    public static NamespacedKey NAMESPACED_KEY = new NamespacedKey("ahilesbuyer", "key");

    public ClickHandler(Main plugin) {
        this.plugin = plugin;
        this.sellZone = plugin.getSellZone();
        this.menusManager = plugin.getMenusManager();
        this.boostManager = plugin.getBoostManager();
        this.autoBuyManager = plugin.getAutoBuyManager();
        this.config = plugin.getCfg();
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        double totalScores;
        HumanEntity humanEntity;
        Inventory clickedInventory = event.getClickedInventory();
        if (clickedInventory == null || !((humanEntity = event.getWhoClicked()) instanceof Player)) {
            return;
        }
        Player player = (Player)humanEntity;
        Inventory topInventory = event.getInventory();
        InventoryHolder inventoryHolder = topInventory.getHolder();
        if (!(inventoryHolder instanceof Menus)) {
            return;
        }
        Menus menu = (Menus)inventoryHolder;
        if (event.isShiftClick() && clickedInventory.equals((Object)player.getInventory())) {
            boolean foundSellZone = false;
            for (MenuButtons button : menu.getButtons()) {
                ItemStack itemInSlot;
                if (!button.isSellZone() || (itemInSlot = topInventory.getItem(button.getSlotButton().intValue())) != null) continue;
                foundSellZone = true;
                break;
            }
            if (!foundSellZone) {
                event.setCancelled(true);
                return;
            }
        }
        double totalMoney = 0.0;
        double finalTotalScores = totalScores = 0.0;
        Bukkit.getScheduler().runTaskLaterAsynchronously((Plugin)this.plugin, () -> {
            ArrayList<ItemStack> itemStacks = new ArrayList<ItemStack>();
            block0: for (int i = 0; i < topInventory.getSize(); ++i) {
                ItemStack itemStack = topInventory.getItem(i);
                if (itemStack == null) continue;
                for (MenuButtons btn : menu.getButtons()) {
                    if (btn.getSlotButton() != i || !btn.isSellZone()) continue;
                    itemStacks.add(itemStack);
                    continue block0;
                }
            }
            this.sellZone.checkItem(itemStacks, this.plugin.getItemPrice(), player);
            for (MenuButtons btn : menu.getButtons()) {
                // Не обновляем кнопку статуса автоскупки - она обновляется сразу при клике
                List<String> btnCommands = btn.getCommand();
                if (btnCommands != null && btnCommands.contains("[AUTOBUY_STATUS_TOGGLE]")) {
                    continue;
                }
                this.menusManager.updateMenu(btn, topInventory, this.sellZone.getCountPlayerString(player.getUniqueId(), Integer.valueOf(String.valueOf(this.df.format(finalTotalScores)))), player);
            }
        }, 10L);
        boolean isSellZoneSlot = false;
        for (MenuButtons button : menu.getButtons()) {
            if (!button.isSellZone() || event.getSlot() != button.getSlotButton().intValue()) continue;
            isSellZoneSlot = true;
            break;
        }
        if (!isSellZoneSlot && clickedInventory.equals((Object)topInventory)) {
            event.setCancelled(true);
        }
        if (clickedInventory.equals((Object)topInventory)) {
            for (MenuButtons button : menu.getButtons()) {
                List<String> clickTypeCommands;
                if (event.getSlot() != button.getSlotButton().intValue()) continue;
                if (button.isSellZone()) {
                    return;
                }
                ClickType clickType = event.getClick();
                if (!button.checkRequirements(player, clickType)) {
                    event.setCancelled(true);
                    return;
                }
                event.setCancelled(true);
                ArrayList<String> commandsToExecute = new ArrayList<String>();
                Map<ClickType, List<String>> commandsMap = button.getCommands();
                if (commandsMap != null && (clickTypeCommands = commandsMap.get(clickType)) != null) {
                    commandsToExecute.addAll(clickTypeCommands);
                }
                if (button.getCommand() != null) {
                    commandsToExecute.addAll(button.getCommand());
                }
                boolean sellAllExecuted = false;
                for (String command : commandsToExecute) {
                    if (command.equalsIgnoreCase("[sell_all]")) {
                        if (sellAllExecuted) continue;
                        ArrayList<ItemStack> itemsToRemove = new ArrayList<ItemStack>();
                        for (MenuButtons btn : menu.getButtons()) {
                            ItemStack item;
                            if (!btn.isSellZone() || (item = topInventory.getItem(btn.getSlotButton().intValue())) == null || !ClickHandler.isIsRegularItem(item)) continue;
                            Map.Entry<String, PriseItemLoader.PotionData> potionMatch = PriseItemLoader.matchPotion(item, this.plugin.getPotionPrices());
                            if (potionMatch != null) {
                                double price = potionMatch.getValue().price() * this.boostManager.getPlayerCoefficient(player);
                                int addScores = potionMatch.getValue().addScores();
                                totalMoney += price * (double)item.getAmount();
                                totalScores += (double)(addScores * item.getAmount());
                                itemsToRemove.add(item);
                                continue;
                            }
                            PriseItemLoader.ItemData itemData = this.plugin.getItemPrice(item.getType().name());
                            if (itemData == null) continue;
                            double price = itemData.price() * this.boostManager.getPlayerCoefficient(player);
                            int addScores = itemData.addScores();
                            totalMoney += price * (double)item.getAmount();
                            totalScores += (double)(addScores * item.getAmount());
                            itemsToRemove.add(item);
                        }
                        block5: for (ItemStack item : itemsToRemove) {
                            for (MenuButtons btn : menu.getButtons()) {
                                if (!btn.isSellZone() || !item.equals((Object)topInventory.getItem(btn.getSlotButton().intValue()))) continue;
                                topInventory.setItem(btn.getSlotButton().intValue(), null);
                                continue block5;
                            }
                        }
                        if (totalMoney > 0.0 || totalScores > 0.0) {
                            this.plugin.getEconomy().depositPlayer((OfflinePlayer)player, totalMoney);
                            this.boostManager.addPlayerScores(player, totalScores);
                            player.sendMessage(Hex.hex(this.config.getSellMsg().replace("%sell_pay%", String.valueOf(this.df.format(totalMoney))).replace("%sell_score%", String.valueOf(totalScores))));
                        } else {
                            player.sendMessage(Hex.hex(this.config.getNoItemsMsg()));
                        }
                        sellAllExecuted = true;
                        continue;
                    }
                    this.executeCommand(player, command, button);
                }
                return;
            }
        }
    }

    public static boolean isIsRegularItem(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        return meta != null && (!meta.hasDisplayName() || meta.getDisplayName().isEmpty()) && !meta.hasLore() && !meta.hasAttributeModifiers() && !meta.hasEnchants() && !meta.hasCustomModelData();
    }

    private void sell_item(Player player, String type, MenuButtons button) {
        double sumCount = 0.0;
        int totalScores = 0;
        ItemStack air = new ItemStack(Material.AIR);
        boolean isPotion = button.isPotionButton();
        String potionKey = isPotion ? button.findPotionKey(this.plugin.getPotionPrices()) : null;
        PriseItemLoader.PotionData potionData = potionKey != null ? this.plugin.getPotionPrice(potionKey) : null;
        Material targetType = button.getMaterialButton();
        if (type.equalsIgnoreCase("all")) {
            for (ItemStack var : player.getInventory().getContents()) {
                int scores;
                double totalPrice;
                if (var == null) continue;
                if (isPotion) {
                    Map.Entry<String, PriseItemLoader.PotionData> match;
                    if (!PriseItemLoader.isPotionMaterial(var.getType()) || (match = PriseItemLoader.matchPotion(var, this.plugin.getPotionPrices())) == null || !match.getKey().equals(potionKey) || potionData == null) continue;
                    int amount = var.getAmount();
                    totalPrice = potionData.price() * (double)amount;
                    scores = potionData.addScores() * amount;
                    this.plugin.getEconomy().depositPlayer((OfflinePlayer)player, totalPrice);
                    sumCount += totalPrice * this.boostManager.getPlayerCoefficient(player);
                    totalScores += scores;
                    player.getInventory().removeItem(new ItemStack[]{var});
                    continue;
                }
                if (!targetType.equals((Object)var.getType())) continue;
                int amount = var.getAmount();
                PriseItemLoader.ItemData itemData = this.plugin.getItemPrice(targetType.name());
                if (itemData == null || !(itemData.price() > 0.0)) continue;
                totalPrice = itemData.price() * (double)amount;
                scores = itemData.addScores() * amount;
                this.plugin.getEconomy().depositPlayer((OfflinePlayer)player, totalPrice);
                sumCount += totalPrice * this.boostManager.getPlayerCoefficient(player);
                totalScores += scores;
                player.getInventory().removeItem(new ItemStack[]{new ItemStack(targetType, amount)});
            }
        } else {
            int amount;
            try {
                amount = Integer.parseInt(type);
            }
            catch (NumberFormatException e) {
                player.sendMessage("\u00a7cError: invalid amount format. Please specify a number or 'all'.");
                return;
            }
            for (ItemStack var : player.getInventory().getContents()) {
                if (var == null || var.getAmount() < amount) continue;
                if (isPotion) {
                    Map.Entry<String, PriseItemLoader.PotionData> match;
                    if (!PriseItemLoader.isPotionMaterial(var.getType()) || (match = PriseItemLoader.matchPotion(var, this.plugin.getPotionPrices())) == null || !match.getKey().equals(potionKey) || potionData == null) continue;
                    double totalPrice = potionData.price() * (double)amount;
                    int scores = potionData.addScores() * amount;
                    this.plugin.getEconomy().depositPlayer((OfflinePlayer)player, totalPrice);
                    sumCount += totalPrice * this.boostManager.getPlayerCoefficient(player);
                    totalScores += scores;
                    PlayerInventory inv = player.getInventory();
                    ItemStack toRemove = var.clone();
                    toRemove.setAmount(amount);
                    if (player.getEquipment().getItemInOffHand() != null && player.getEquipment().getItemInOffHand().isSimilar(toRemove)) {
                        player.getEquipment().setItemInOffHand(air);
                    }
                    inv.removeItem(new ItemStack[]{toRemove});
                    break;
                }
                if (!targetType.equals((Object)var.getType())) continue;
                ItemStack item = new ItemStack(targetType, amount);
                PriseItemLoader.ItemData itemData = this.plugin.getItemPrice(targetType.name());
                if (itemData == null || !(itemData.price() > 0.0)) break;
                double totalPrice = itemData.price() * (double)amount;
                int scores = itemData.addScores() * amount;
                this.plugin.getEconomy().depositPlayer((OfflinePlayer)player, totalPrice);
                sumCount += totalPrice * this.boostManager.getPlayerCoefficient(player);
                totalScores += scores;
                PlayerInventory inv = player.getInventory();
                if (player.getEquipment().getItemInOffHand() != null && player.getEquipment().getItemInOffHand().isSimilar(item)) {
                    player.getEquipment().setItemInOffHand(air);
                }
                if (inv.getHelmet() != null && inv.getHelmet().isSimilar(item)) {
                    inv.setHelmet(air);
                }
                if (inv.getChestplate() != null && inv.getChestplate().isSimilar(item)) {
                    inv.setChestplate(air);
                }
                if (inv.getLeggings() != null && inv.getLeggings().isSimilar(item)) {
                    inv.setLeggings(air);
                }
                if (inv.getBoots() != null && inv.getBoots().isSimilar(item)) {
                    inv.setBoots(air);
                }
                inv.removeItem(new ItemStack[]{item});
                break;
            }
        }
        if (sumCount > 0.0) {
            player.sendMessage(Hex.hex(this.config.getSellMsg().replace("%sell_pay%", String.valueOf(this.df.format(sumCount))).replace("%sell_score%", String.valueOf(totalScores))));
        } else {
            player.sendMessage(Hex.hex(this.config.getNoItemsMsg()));
        }
        if (totalScores > 0) {
            this.boostManager.addPlayerScores(player, totalScores);
        }
    }

    private void executeCommand(Player player, String command, MenuButtons button) {
        String[] args = command.split(" ");
        String withoutCMD = command.replace(args[0] + " ", "");
        if (args[0].equalsIgnoreCase("[sell_item]")) {
            this.sell_item(player, withoutCMD, button);
            return;
        }
        UUID playerId = player.getUniqueId();
        if (command.contains("%sell_pay%") || command.contains("%sell_score%")) {
            double sumCount = 0.0;
            int totalScores = 0;
            Inventory topInventory = player.getOpenInventory().getTopInventory();
            InventoryHolder inventoryHolder = topInventory.getHolder();
            if (inventoryHolder instanceof Menus) {
                Menus menu = (Menus)inventoryHolder;
                for (MenuButtons btn : menu.getButtons()) {
                    ItemStack item;
                    if (!btn.isSellZone() || (item = topInventory.getItem(btn.getSlotButton().intValue())) == null || !ClickHandler.isIsRegularItem(item)) continue;
                    Map.Entry<String, PriseItemLoader.PotionData> potionMatch = PriseItemLoader.matchPotion(item, this.plugin.getPotionPrices());
                    if (potionMatch != null) {
                        double price = potionMatch.getValue().price() * this.boostManager.getPlayerCoefficient(player);
                        int addScores = potionMatch.getValue().addScores();
                        sumCount += price * (double)item.getAmount();
                        totalScores += addScores * item.getAmount();
                        continue;
                    }
                    PriseItemLoader.ItemData itemData = this.plugin.getItemPrice(item.getType().name());
                    if (itemData == null) continue;
                    double price = itemData.price() * this.boostManager.getPlayerCoefficient(player);
                    int addScores = itemData.addScores();
                    sumCount += price * (double)item.getAmount();
                    totalScores += addScores * item.getAmount();
                }
            }
            command = command.replace("%sell_pay%", String.valueOf(this.df.format(sumCount))).replace("%sell_score%", String.valueOf(totalScores));
        }
        command = PlaceholderAPI.setPlaceholders((Player)player, (String)command);
        switch (command.toLowerCase()) {
            case "[autobuy_item_toggle]": {
                if (button.isPotionButton()) {
                    String potionKey = button.findPotionKey(this.plugin.getPotionPrices());
                    if (potionKey != null) {
                        this.autoBuyManager.getPlayerData(this.plugin, playerId).togglePotion(potionKey);
                    }
                } else {
                    String materialName = button.getMaterialButton().name();
                    this.autoBuyManager.getPlayerData(this.plugin, playerId).toggleItem(materialName);
                }
                this.menusManager.updateMenu(button, player.getOpenInventory().getTopInventory(), this.sellZone.getCountPlayerString(playerId, 0), player);
                break;
            }
            case "[autobuy_status_toggle]": {
                AutoBuy autoBuy = this.autoBuyManager.getPlayerData(this.plugin, playerId);
                
                // Просто инвертируем статус как в enable_all
                autoBuy.setAutoBuyEnabled(!autoBuy.isAutoBuyEnabled());
                
                // Обновляем кнопку один раз
                this.menusManager.updateMenu(button, player.getOpenInventory().getTopInventory(), this.sellZone.getCountPlayerString(playerId, 0), player);
                break;
            }
            case "[enable_all]": {
                Map.Entry<String, PriseItemLoader.PotionData> potionMatch;
                ItemMeta contentMeta;
                for (ItemStack content : player.getOpenInventory().getTopInventory().getContents()) {
                    if (content == null || (contentMeta = content.getItemMeta()) == null || contentMeta.getPersistentDataContainer().has(NAMESPACED_KEY, PersistentDataType.INTEGER)) continue;
                    if (PriseItemLoader.isPotionMaterial(content.getType())) {
                        potionMatch = PriseItemLoader.matchPotion(content, this.plugin.getPotionPrices());
                        if (potionMatch == null) continue;
                        this.autoBuyManager.getPlayerData(this.plugin, playerId).addPotion(potionMatch.getKey());
                        continue;
                    }
                    this.autoBuyManager.getPlayerData(this.plugin, playerId).addItem(content.getType().name());
                }
                this.menusManager.updateMenu(button, player.getOpenInventory().getTopInventory(), this.sellZone.getCountPlayerString(playerId, 0), player);
                break;
            }
            case "[disable_all]": {
                Map.Entry<String, PriseItemLoader.PotionData> potionMatch;
                ItemMeta contentMeta;
                for (ItemStack content : player.getOpenInventory().getTopInventory().getContents()) {
                    if (content == null || (contentMeta = content.getItemMeta()) == null || contentMeta.getPersistentDataContainer().has(NAMESPACED_KEY, PersistentDataType.INTEGER)) continue;
                    if (PriseItemLoader.isPotionMaterial(content.getType())) {
                        potionMatch = PriseItemLoader.matchPotion(content, this.plugin.getPotionPrices());
                        if (potionMatch == null) continue;
                        this.autoBuyManager.getPlayerData(this.plugin, playerId).removePotion(potionMatch.getKey());
                        continue;
                    }
                    this.autoBuyManager.getPlayerData(this.plugin, playerId).removeItem(content.getType().name());
                }
                break;
            }
            default: {
                this.plugin.getActions().execute(player, command);
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory topInventory = event.getInventory();
        InventoryHolder inventoryHolder = topInventory.getHolder();
        if (!(inventoryHolder instanceof Menus)) {
            return;
        }
        Menus menu = (Menus)inventoryHolder;
        Player player = (Player)event.getWhoClicked();
        for (Integer slot : event.getRawSlots()) {
            if (slot >= topInventory.getSize()) continue;
            boolean isAllowedSlot = false;
            for (MenuButtons button : menu.getButtons()) {
                if (!slot.equals(button.getSlotButton()) || !button.isSellZone()) continue;
                isAllowedSlot = true;
                break;
            }
            if (isAllowedSlot) continue;
            event.setCancelled(true);
            return;
        }
        ArrayList<ItemStack> itemStacks = new ArrayList<ItemStack>();
        block2: for (int i = 0; i < topInventory.getSize(); ++i) {
            ItemStack itemStack = topInventory.getItem(i);
            if (itemStack == null) continue;
            for (MenuButtons btn : menu.getButtons()) {
                if (btn.getSlotButton() != i || !btn.isSellZone()) continue;
                itemStacks.add(itemStack);
                continue block2;
            }
        }
        this.sellZone.checkItem(itemStacks, this.plugin.getItemPrice(), player);
        for (MenuButtons btn : menu.getButtons()) {
            this.menusManager.updateMenu(btn, topInventory, this.sellZone.getCountPlayerString(player.getUniqueId(), 0), player);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player)event.getPlayer();
        UUID playerUUID = player.getUniqueId();
        Inventory topInventory = event.getInventory();
        InventoryHolder inventoryHolder = topInventory.getHolder();
        if (!(inventoryHolder instanceof Menus)) {
            return;
        }
        Menus menu = (Menus)inventoryHolder;
        menu.getButtons().stream().filter(MenuButtons::isSellZone).forEach(button -> {
            ItemStack item = topInventory.getItem(button.getSlotButton().intValue());
            if (item != null && !item.getItemMeta().getPersistentDataContainer().has(NAMESPACED_KEY, PersistentDataType.STRING)) {
                if (player.getInventory().firstEmpty() == -1) {
                    player.getWorld().dropItem(player.getLocation(), item);
                } else {
                    player.getInventory().addItem(new ItemStack[]{item});
                }
                topInventory.setItem(button.getSlotButton().intValue(), null);
            }
        });
        this.sellZone.getCountPlayer().remove(playerUUID);
    }
}
