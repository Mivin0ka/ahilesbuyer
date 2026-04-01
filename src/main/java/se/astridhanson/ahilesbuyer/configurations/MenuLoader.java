/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.configurations;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.inventory.ClickType;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.configurations.Config;
import se.astridhanson.ahilesbuyer.menus.ClickRequirement;
import se.astridhanson.ahilesbuyer.menus.MenuButtons;
import se.astridhanson.ahilesbuyer.menus.Menus;

public class MenuLoader {
    private final Main plugin;
    private final Config config;
    public final Map<String, Menus> listMenu = new HashMap<String, Menus>();

    public MenuLoader(Main plugin) {
        this.plugin = plugin;
        this.config = plugin.getCfg();
    }

    public void loadMenus(File dataFolder) {
        for (String menuId : this.config.getMenus().keySet()) {
            File menuFile = new File(dataFolder, this.config.getMenus().get(menuId));
            if (menuFile.exists()) {
                this.loadMenuFromFile(menuId, menuFile);
                continue;
            }
            this.plugin.getDataFolder().mkdirs();
            String resourcePath = "Menu/" + menuId + ".yml";
            try {
                this.plugin.saveResource(resourcePath, true);
                this.plugin.getLogger().info("Successfully copied menu file: " + resourcePath);
            } catch (Exception e) {
                this.plugin.getLogger().warning("Failed to copy menu file: " + resourcePath + " - " + e.getMessage());
                continue;
            }
            if (menuFile.exists()) {
                this.loadMenuFromFile(menuId, menuFile);
            } else {
                this.plugin.getLogger().warning("Menu file still not found after copying: " + menuFile.getAbsolutePath());
            }
        }
    }

    private void loadMenuFromFile(String menuId, File menuFile) {
        YamlConfiguration menuConfig = YamlConfiguration.loadConfiguration((File)menuFile);
        String titleMenu = menuConfig.getString("title");
        int size = menuConfig.getInt("size");
        List commandOpenMenu = menuConfig.getStringList("open_commands");
        String permissionOpenMenu = menuConfig.getString("open_permission");
        ArrayList<MenuButtons> buttons = new ArrayList<MenuButtons>();
        if (menuConfig.contains("Items")) {
            for (String buttonKey : menuConfig.getConfigurationSection("Items").getKeys(false)) {
                String materialName = menuConfig.getString("Items." + buttonKey + ".material");
                Object slotString = menuConfig.get("Items." + buttonKey + ".slot");
                List<Integer> slots = this.parseSlots(slotString);
                String titleButton = menuConfig.getString("Items." + buttonKey + ".display_name");
                List loreButton = menuConfig.getStringList("Items." + buttonKey + ".lore");
                boolean hide_enchantments = menuConfig.getBoolean("Items." + buttonKey + ".hide_enchantments", false);
                boolean hide_attributes = menuConfig.getBoolean("Items." + buttonKey + ".hide_attributes", false);
                boolean enchanted = menuConfig.getBoolean("Items." + buttonKey + ".enchanted", false);
                HashMap<ClickType, List<String>> commandsMap = new HashMap<ClickType, List<String>>();
                this.addCommandsToMap(commandsMap, ClickType.LEFT, menuConfig.getStringList("Items." + buttonKey + ".left_click_commands"));
                this.addCommandsToMap(commandsMap, ClickType.RIGHT, menuConfig.getStringList("Items." + buttonKey + ".right_click_commands"));
                this.addCommandsToMap(commandsMap, ClickType.MIDDLE, menuConfig.getStringList("Items." + buttonKey + ".middle_click_commands"));
                this.addCommandsToMap(commandsMap, ClickType.SHIFT_LEFT, menuConfig.getStringList("Items." + buttonKey + ".shift_left_click_commands"));
                this.addCommandsToMap(commandsMap, ClickType.SHIFT_RIGHT, menuConfig.getStringList("Items." + buttonKey + ".shift_right_click_commands"));
                this.addCommandsToMap(commandsMap, ClickType.DROP, menuConfig.getStringList("Items." + buttonKey + ".drop_commands"));
                List oldCommands = menuConfig.getStringList("Items." + buttonKey + ".click_commands");
                if (!oldCommands.isEmpty()) {
                    if (!commandsMap.containsKey(ClickType.LEFT)) {
                        this.addCommandsToMap(commandsMap, ClickType.LEFT, oldCommands);
                    }
                    if (!commandsMap.containsKey(ClickType.RIGHT)) {
                        this.addCommandsToMap(commandsMap, ClickType.RIGHT, oldCommands);
                    }
                    if (!commandsMap.containsKey(ClickType.SHIFT_LEFT)) {
                        this.addCommandsToMap(commandsMap, ClickType.SHIFT_LEFT, oldCommands);
                    }
                    if (!commandsMap.containsKey(ClickType.SHIFT_RIGHT)) {
                        this.addCommandsToMap(commandsMap, ClickType.SHIFT_RIGHT, oldCommands);
                    }
                    if (!commandsMap.containsKey(ClickType.MIDDLE)) {
                        this.addCommandsToMap(commandsMap, ClickType.MIDDLE, oldCommands);
                    }
                    if (!commandsMap.containsKey(ClickType.DROP)) {
                        this.addCommandsToMap(commandsMap, ClickType.DROP, oldCommands);
                    }
                }
                Map<String, ClickRequirement> requirements = this.loadRequirements((FileConfiguration)menuConfig, "Items." + buttonKey + ".click_requirement");
                HashMap<ClickType, Map<String, ClickRequirement>> clickTypeRequirements = new HashMap<ClickType, Map<String, ClickRequirement>>();
                clickTypeRequirements.put(ClickType.LEFT, this.loadRequirements((FileConfiguration)menuConfig, "Items." + buttonKey + ".left_click_requirement"));
                clickTypeRequirements.put(ClickType.RIGHT, this.loadRequirements((FileConfiguration)menuConfig, "Items." + buttonKey + ".right_click_requirement"));
                clickTypeRequirements.put(ClickType.SHIFT_LEFT, this.loadRequirements((FileConfiguration)menuConfig, "Items." + buttonKey + ".shift_left_click_requirement"));
                clickTypeRequirements.put(ClickType.SHIFT_RIGHT, this.loadRequirements((FileConfiguration)menuConfig, "Items." + buttonKey + ".shift_right_click_requirement"));
                clickTypeRequirements.put(ClickType.DROP, this.loadRequirements((FileConfiguration)menuConfig, "Items." + buttonKey + ".drop_requirement"));
                for (int slot : slots) {
                    MenuButtons menuButton = new MenuButtons(buttonKey, slot, titleButton, loreButton, materialName, commandsMap, oldCommands, hide_enchantments, hide_attributes, enchanted, requirements, clickTypeRequirements);
                    buttons.add(menuButton);
                }
            }
        }
        Menus menu = new Menus(menuId, titleMenu, size, commandOpenMenu, permissionOpenMenu, buttons);
        this.listMenu.put(menuId, menu);
    }

    private Map<String, ClickRequirement> loadRequirements(FileConfiguration config, String path) {
        HashMap<String, ClickRequirement> requirements = new HashMap<String, ClickRequirement>();
        if (config.contains(path)) {
            for (String reqName : config.getConfigurationSection(path).getKeys(false)) {
                String type = config.getString(path + "." + reqName + ".type");
                String input = config.getString(path + "." + reqName + ".input");
                String permission = config.getString(path + "." + reqName + ".permission");
                String output = config.getString(path + "." + reqName + ".output");
                List denyCommands = config.getStringList(path + "." + reqName + ".deny_commands");
                if (type == null || input == null) continue;
                requirements.put(reqName, new ClickRequirement(this.plugin, type, input, permission, output, denyCommands));
            }
        }
        return requirements;
    }

    private void addCommandsToMap(Map<ClickType, List<String>> map, ClickType clickType, List<String> commands) {
        if (commands != null && !commands.isEmpty()) {
            map.put(clickType, commands);
        }
    }

    public List<Integer> parseSlots(Object slotObject) {
        ArrayList<Integer> slots = new ArrayList<Integer>();
        if (slotObject instanceof Integer) {
            slots.add((Integer)slotObject);
        } else if (slotObject instanceof String) {
            String slotString = ((String)slotObject).trim();
            slots.addAll(this.parseSlotString(slotString));
        } else if (slotObject instanceof List) {
            for (Object obj : (List)slotObject) {
                if (obj instanceof Integer) {
                    slots.add((Integer)obj);
                    continue;
                }
                if (!(obj instanceof String)) continue;
                slots.addAll(this.parseSlotString((String)obj));
            }
        } else {
            Bukkit.getLogger().warning("Unknown slot format: " + String.valueOf(slotObject));
        }
        return slots;
    }

    private List<Integer> parseSlotString(String slotString) {
        ArrayList<Integer> slots = new ArrayList<Integer>();
        if (slotString.contains("-")) {
            try {
                String[] range = slotString.split("-");
                int start = Integer.parseInt(range[0].trim());
                int end = Integer.parseInt(range[1].trim());
                for (int i = start; i <= end; ++i) {
                    slots.add(i);
                }
            }
            catch (NumberFormatException e) {
                Bukkit.getLogger().warning("Error parsing slot range: " + slotString);
            }
        } else {
            try {
                slots.add(Integer.parseInt(slotString));
            }
            catch (NumberFormatException e) {
                Bukkit.getLogger().warning("Error parsing slot: " + slotString);
            }
        }
        return slots;
    }

    @Generated
    public Map<String, Menus> getListMenu() {
        return this.listMenu;
    }
}
