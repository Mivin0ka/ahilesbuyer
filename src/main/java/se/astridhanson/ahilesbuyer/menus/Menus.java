/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.menus;

import java.util.List;
import lombok.Generated;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;
import se.astridhanson.ahilesbuyer.menus.MenuButtons;

public class Menus
implements InventoryHolder {
    String id;
    String title;
    Integer size;
    List<String> open_commands;
    String open_permission;
    List<MenuButtons> buttons;

    public Menus(String id, String title, Integer size, List<String> open_commands, String open_permission, List<MenuButtons> buttons) {
        this.id = id;
        this.title = title;
        this.size = size;
        this.open_commands = open_commands;
        this.open_permission = open_permission;
        this.buttons = buttons;
    }

    @NotNull
    public Inventory getInventory() {
        return null;
    }

    @Generated
    public String getId() {
        return this.id;
    }

    @Generated
    public String getTitle() {
        return this.title;
    }

    @Generated
    public Integer getSize() {
        return this.size;
    }

    @Generated
    public List<String> getOpen_commands() {
        return this.open_commands;
    }

    @Generated
    public String getOpen_permission() {
        return this.open_permission;
    }

    @Generated
    public List<MenuButtons> getButtons() {
        return this.buttons;
    }
}
