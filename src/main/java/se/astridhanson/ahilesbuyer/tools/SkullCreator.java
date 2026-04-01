/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.tools;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

public class SkullCreator {
    private static boolean warningPosted = false;

    private SkullCreator() {
    }

    public static ItemStack createSkull() {
        SkullCreator.checkLegacy();
        try {
            return new ItemStack(Material.valueOf((String)"PLAYER_HEAD"));
        }
        catch (IllegalArgumentException e) {
            return new ItemStack(Material.valueOf((String)"SKULL_ITEM"), 1, (short)3);
        }
    }

    public static ItemStack itemFromName(String name) {
        return SkullCreator.itemWithName(SkullCreator.createSkull(), name);
    }

    public static ItemStack itemFromUrl(String url) {
        // Simplified version - returns basic skull
        return SkullCreator.createSkull();
    }

    public static ItemStack itemFromBase64(String base64) {
        // Simplified version - returns basic skull
        return SkullCreator.createSkull();
    }

    @Deprecated
    public static ItemStack itemWithName(ItemStack item, String name) {
        SkullCreator.notNull(item, "item");
        SkullCreator.notNull(name, "name");
        SkullMeta meta = (SkullMeta)item.getItemMeta();
        if (meta != null) {
            meta.setOwner(name);
        }
        item.setItemMeta((ItemMeta)meta);
        return item;
    }

    public static ItemStack itemWithUrl(ItemStack item, String url) {
        // Simplified version - returns original item
        return item;
    }

    public static ItemStack itemWithBase64(ItemStack item, String base64) {
        // Simplified version - returns original item
        return item;
    }

    @Deprecated
    public static void blockWithName(Block block, String name) {
        SkullCreator.notNull(block, "block");
        SkullCreator.notNull(name, "name");
        Skull state = (Skull)block.getState();
        state.setOwningPlayer(Bukkit.getOfflinePlayer((String)name));
        state.update(false, false);
    }

    private static void notNull(Object o, String name) {
        if (o == null) {
            throw new NullPointerException(name + " should not be null!");
        }
    }

    private static void checkLegacy() {
        try {
            Material.class.getDeclaredField("PLAYER_HEAD");
            Material.valueOf((String)"SKULL");
            if (!warningPosted) {
                Bukkit.getLogger().warning("SKULLCREATOR API - Using the legacy bukkit API with 1.13+ bukkit versions is not supported!");
                warningPosted = true;
            }
        }
        catch (IllegalArgumentException | NoSuchFieldException exception) {
            // empty catch block
        }
    }
}
