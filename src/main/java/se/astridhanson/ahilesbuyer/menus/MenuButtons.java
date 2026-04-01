/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.menus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionType;
import se.astridhanson.ahilesbuyer.configurations.PriseItemLoader;
import se.astridhanson.ahilesbuyer.menus.ClickRequirement;
import se.astridhanson.ahilesbuyer.tools.SkullCreator;

public class MenuButtons {
    String buttonKey;
    Integer slotButton;
    String TitleButton;
    boolean hide_enchantments;
    boolean hide_attributes;
    boolean enchanted;
    List<String> loreButton;
    String materialButton;
    List<String> command;
    Map<ClickType, List<String>> commands;
    private final Map<String, ClickRequirement> clickRequirements;
    private final Map<ClickType, Map<String, ClickRequirement>> clickTypeRequirements;

    public MenuButtons(String buttonKey, Integer slotButton, String titleButton, List<String> loreButton, String materialButton, Map<ClickType, List<String>> commands, List<String> command, boolean hide_enchantments, boolean hide_attributes, boolean enchanted, Map<String, ClickRequirement> clickRequirements, Map<ClickType, Map<String, ClickRequirement>> clickTypeRequirements) {
        this.buttonKey = buttonKey;
        this.slotButton = slotButton;
        this.TitleButton = titleButton;
        this.loreButton = loreButton;
        this.command = command;
        this.materialButton = materialButton;
        this.commands = commands;
        this.hide_enchantments = hide_enchantments;
        this.hide_attributes = hide_attributes;
        this.enchanted = enchanted;
        this.clickRequirements = clickRequirements != null ? clickRequirements : new HashMap();
        this.clickTypeRequirements = clickTypeRequirements != null ? clickTypeRequirements : new HashMap();
    }

    public boolean isPotionButton() {
        return this.materialButton != null && this.materialButton.contains(":") && !this.materialButton.startsWith("basehead-");
    }

    public String findPotionKey(Map<String, PriseItemLoader.PotionData> potionPrices) {
        if (!this.isPotionButton() || potionPrices == null) {
            return null;
        }
        String[] parts = this.materialButton.split(":");
        if (parts.length < 2) {
            return null;
        }
        String potionType = parts[1].toUpperCase();
        int level = parts.length > 2 ? Integer.parseInt(parts[2]) : 1;
        int amplifier = level - 1;
        for (Map.Entry<String, PriseItemLoader.PotionData> entry : potionPrices.entrySet()) {
            if (!entry.getValue().type().equalsIgnoreCase(potionType) || entry.getValue().amplifier() != amplifier) continue;
            return entry.getKey();
        }
        return null;
    }

    public boolean checkRequirements(Player player, ClickType clickType) {
        if (!this.checkGeneralRequirements(player)) {
            return false;
        }
        if (clickType != null && this.clickTypeRequirements.containsKey(clickType)) {
            for (ClickRequirement requirement : this.clickTypeRequirements.get(clickType).values()) {
                if (requirement.check(player)) continue;
                requirement.runDenyCommands(player);
                return false;
            }
        }
        return true;
    }

    private boolean checkGeneralRequirements(Player player) {
        if (this.clickRequirements.isEmpty()) {
            return true;
        }
        for (ClickRequirement requirement : this.clickRequirements.values()) {
            if (requirement.check(player)) continue;
            requirement.runDenyCommands(player);
            return false;
        }
        return true;
    }

    public Material getMaterialButton() {
        if (this.isPotionButton()) {
            return Material.valueOf((String)this.materialButton.split(":")[0].toUpperCase());
        }
        if (this.materialButton.startsWith("basehead-")) {
            return Material.valueOf((String)SkullCreator.createSkull().getType().name());
        }
        return Material.valueOf((String)this.materialButton);
    }

    public ItemStack getItemStackofMaterial() {
        ItemStack itemStack;
        if (this.isPotionButton()) {
            String[] parts = this.materialButton.split(":");
            Material material = Material.valueOf((String)parts[0].toUpperCase());
            ItemStack itemStack2 = new ItemStack(material);
            PotionMeta meta = (PotionMeta)itemStack2.getItemMeta();
            if (meta != null && parts.length >= 2) {
                PotionType potionType = PotionType.valueOf((String)parts[1].toUpperCase());
                int level = parts.length > 2 ? Integer.parseInt(parts[2]) : 1;
                boolean upgraded = level >= 2;
                meta.setBasePotionData(new PotionData(potionType, false, upgraded));
                itemStack2.setItemMeta((ItemMeta)meta);
            }
            return itemStack2;
        }
        if (this.materialButton.startsWith("basehead-")) {
            try {
                itemStack = SkullCreator.itemFromBase64(this.materialButton.replace("basehead-", ""));
            }
            catch (Exception e) {
                Bukkit.getLogger().warning("Error creating custom skull: " + e.getMessage());
                itemStack = new ItemStack(Material.PLAYER_HEAD);
            }
        } else {
            itemStack = new ItemStack(Material.valueOf((String)this.materialButton));
        }
        return itemStack;
    }

    public List<String> getAllCommands() {
        ArrayList<String> allCommands = new ArrayList<String>(this.command);
        for (List<String> commands : this.commands.values()) {
            allCommands.addAll(commands);
        }
        return allCommands;
    }

    public boolean isSellZone() {
        return this.command.contains("[sell_zone]");
    }

    @Generated
    public String getButtonKey() {
        return this.buttonKey;
    }

    @Generated
    public Integer getSlotButton() {
        return this.slotButton;
    }

    @Generated
    public String getTitleButton() {
        return this.TitleButton;
    }

    @Generated
    public boolean isHide_enchantments() {
        return this.hide_enchantments;
    }

    @Generated
    public boolean isHide_attributes() {
        return this.hide_attributes;
    }

    @Generated
    public boolean isEnchanted() {
        return this.enchanted;
    }

    @Generated
    public List<String> getLoreButton() {
        return this.loreButton;
    }

    @Generated
    public List<String> getCommand() {
        return this.command;
    }

    @Generated
    public Map<ClickType, List<String>> getCommands() {
        return this.commands;
    }

    @Generated
    public Map<String, ClickRequirement> getClickRequirements() {
        return this.clickRequirements;
    }

    @Generated
    public Map<ClickType, Map<String, ClickRequirement>> getClickTypeRequirements() {
        return this.clickTypeRequirements;
    }
}
