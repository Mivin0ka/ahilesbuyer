/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.functions;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.configurations.Config;
import se.astridhanson.ahilesbuyer.functions.Boost;

public class BoostManager {
    private final Main plugin;
    private final Config config;
    private final Map<UUID, Double> cachedScores = new ConcurrentHashMap<UUID, Double>();

    public BoostManager(Main plugin) {
        this.plugin = plugin;
        this.config = plugin.getCfg();
    }

    public void loadPlayersScores(UUID uuid) {
        Bukkit.getScheduler().runTaskAsynchronously((Plugin)this.plugin, () -> {
            Double result = this.plugin.getDatabase().get("players", uuid, "scores", rs -> {
                try {
                    return rs.getDouble("scores");
                }
                catch (Exception e) {
                    e.printStackTrace();
                    return 0.0;
                }
            });
            double score = result == null ? 0.0 : result;
            Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> this.cachedScores.put(uuid, score));
        });
    }

    public void savePlayerScores(UUID uuid) {
        if (!this.cachedScores.containsKey(uuid)) {
            return;
        }
        double scores = this.cachedScores.get(uuid);
        HashMap<String, Object> data = new HashMap<String, Object>();
        data.put("scores", scores);
        this.plugin.getDatabase().insertOrUpdateSync("players", uuid, data);
    }

    public void savePlayerScoresSync(UUID uuid) {
        if (!this.cachedScores.containsKey(uuid)) {
            return;
        }
        double score = this.cachedScores.get(uuid);
        if (score != 0.0) {
            this.plugin.getDatabase().insertOrUpdate("players", uuid, Collections.singletonMap("scores", score));
        }
    }

    public double getPlayerCoefficient(Player player) {
        double defaultCoefficient = this.config.getDefaultCoefficient();
        double maxLegalCoefficient = this.config.getMaxCoefficient();
        boolean boostersExceptLegal = this.config.isBoosters_except_legal_coefficient();
        double playerScore = this.getCachedScores(player);
        int scoreStep = this.config.getScores();
        double coefficientStep = this.config.getCoefficient();
        int multiplierCount = (int)(playerScore / (double)scoreStep);
        double coefficient = defaultCoefficient + (double)multiplierCount * coefficientStep;
        double baseCoefficient = Math.min(coefficient, maxLegalCoefficient);
        baseCoefficient = Math.max(baseCoefficient, defaultCoefficient);
        double boosterCoefficient = 0.0;
        for (Boost boost : this.config.getBoosts().values()) {
            if (boost.permission() == null || !player.hasPermission(boost.permission())) continue;
            boosterCoefficient += boost.coefficient();
        }
        if (boostersExceptLegal) {
            return this.round(baseCoefficient + boosterCoefficient, 2);
        }
        return this.round(Math.min(baseCoefficient + boosterCoefficient, maxLegalCoefficient), 2);
    }

    public double getCachedScores(Player player) {
        return this.cachedScores.getOrDefault(player.getUniqueId(), 0.0);
    }

    public void addPlayerScores(Player player, double scores) {
        UUID uuid = player.getUniqueId();
        this.cachedScores.merge(uuid, scores, Double::sum);
    }

    public void setPlayerScores(Player player, double scores) {
        UUID uuid = player.getUniqueId();
        this.cachedScores.put(uuid, Math.max(0.0, scores));
    }

    public void removePlayerScores(Player player, double scores) {
        UUID uuid = player.getUniqueId();
        this.cachedScores.compute(uuid, (key, current) -> {
            if (current == null || current <= 0.0) {
                return 0.0;
            }
            return Math.max(0.0, current - scores);
        });
    }

    private double round(double value, int places) {
        double scale = Math.pow(10.0, places);
        return (double)Math.round(value * scale) / scale;
    }

    @Generated
    public Map<UUID, Double> getCachedScores() {
        return this.cachedScores;
    }
}
