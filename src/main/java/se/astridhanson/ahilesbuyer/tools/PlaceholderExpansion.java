/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.tools;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.functions.BoostManager;

public class PlaceholderExpansion
extends me.clip.placeholderapi.expansion.PlaceholderExpansion {
    private final Main plugin;
    private final BoostManager boostManager;

    public PlaceholderExpansion(Main plugin) {
        this.plugin = plugin;
        this.boostManager = plugin.getBoostManager();
    }

    @NotNull
    public String getAuthor() {
        return "@astridhanson";
    }

    public boolean persist() {
        return true;
    }

    @NotNull
    public String getVersion() {
        return this.plugin.getDescription().getVersion();
    }

    public String getIdentifier() {
        return "ahilesbuyer";
    }

    public String onPlaceholderRequest(Player player, String identifier) {
        if (identifier.equalsIgnoreCase("score")) {
            return String.valueOf(this.boostManager.getCachedScores(player));
        }
        if (identifier.equalsIgnoreCase("coefficient")) {
            return String.valueOf(this.boostManager.getPlayerCoefficient(player));
        }
        return null;
    }
}
