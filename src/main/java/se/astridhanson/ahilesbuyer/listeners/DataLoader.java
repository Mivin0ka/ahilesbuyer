/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.functions.AutoBuyManager;
import se.astridhanson.ahilesbuyer.functions.BoostManager;

public class DataLoader
implements Listener {
    private final AutoBuyManager autoBuyManager;
    private final BoostManager boostManager;

    public DataLoader(Main plugin) {
        this.autoBuyManager = plugin.getAutoBuyManager();
        this.boostManager = plugin.getBoostManager();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        this.autoBuyManager.loadPlayerData(e.getPlayer().getUniqueId());
        this.boostManager.loadPlayersScores(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        this.boostManager.savePlayerScores(e.getPlayer().getUniqueId());
        this.boostManager.getCachedScores().remove(e.getPlayer().getUniqueId());
        this.autoBuyManager.unloadPlayerData(e.getPlayer().getUniqueId());
    }
}
