/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.menus;

import java.util.List;
import lombok.Generated;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.tools.Hex;

public class ClickRequirement {
    private final Main plugin;
    private final String type;
    private final String input;
    private final String permission;
    private final String output;
    private final List<String> denyCommands;

    public boolean check(Player player) {
        String input = Hex.setPlaceholders((OfflinePlayer)player, this.input);
        String output = Hex.setPlaceholders((OfflinePlayer)player, this.output);
        if (this.type.equalsIgnoreCase("has permission")) {
            return player.hasPermission(Hex.setPlaceholders((OfflinePlayer)player, this.permission));
        }
        if (this.type.equalsIgnoreCase("string equals")) {
            return input.equalsIgnoreCase(output);
        }
        if (this.type.equalsIgnoreCase("javascript")) {
            String[] args = input.split(" ");
            if (args.length < 3) {
                return false;
            }
            args[0] = Hex.setPlaceholders((OfflinePlayer)player, args[0]);
            args[2] = Hex.setPlaceholders((OfflinePlayer)player, args[2]);
            try {
                int x = Integer.parseInt(args[0]);
                int x1 = Integer.parseInt(args[2]);
                if (args[1].equals(">")) {
                    return x > x1;
                } else if (args[1].equals(">=")) {
                    return x >= x1;
                } else if (args[1].equals("==")) {
                    return x == x1;
                } else if (args[1].equals("!=")) {
                    return x != x1;
                } else if (args[1].equals("<=")) {
                    return x <= x1;
                } else if (args[1].equals("<")) {
                    return x < x1;
                } else {
                    return false;
                }
            }
            catch (NumberFormatException e) {
                return false;
            }
        }
        return false;
    }

    public void runDenyCommands(Player player) {
        for (String command : this.denyCommands) {
            this.plugin.getActions().execute(player, command);
        }
    }

    @Generated
    public Main getPlugin() {
        return this.plugin;
    }

    @Generated
    public String getType() {
        return this.type;
    }

    @Generated
    public String getInput() {
        return this.input;
    }

    @Generated
    public String getPermission() {
        return this.permission;
    }

    @Generated
    public String getOutput() {
        return this.output;
    }

    @Generated
    public List<String> getDenyCommands() {
        return this.denyCommands;
    }

    @Generated
    public ClickRequirement(Main plugin, String type, String input, String permission, String output, List<String> denyCommands) {
        this.plugin = plugin;
        this.type = type;
        this.input = input;
        this.permission = permission;
        this.output = output;
        this.denyCommands = denyCommands;
    }
}
