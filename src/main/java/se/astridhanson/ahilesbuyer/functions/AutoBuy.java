/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.functions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.tools.Database;

public class AutoBuy {
    private final UUID uuid;
    private final List<String> items = new ArrayList<String>();
    private final List<String> potions = new ArrayList<String>();
    private boolean autoBuyEnabled = false;
    private final Main plugin;
    private final Database database;

    public AutoBuy(UUID uuid, Main plugin) {
        this.uuid = uuid;
        this.plugin = plugin;
        this.database = plugin.getDatabase();
    }

    private boolean loaded = false;
    
    public boolean isLoaded() {
        return this.loaded;
    }
    
    public List<String> getItems() {
        return Collections.unmodifiableList(this.items);
    }

    public List<String> getPotions() {
        return Collections.unmodifiableList(this.potions);
    }

    public void setAutoBuyEnabled(boolean enabled) {
        this.autoBuyEnabled = enabled;
        // Сразу сохраняем в базу данных
        Bukkit.getScheduler().runTaskAsynchronously((Plugin)this.plugin, () -> {
            try {
                this.database.set("autobuy", this.uuid, "status", enabled);
            } catch (Exception e) {
                this.plugin.getLogger().warning("Failed to save autobuy status for " + this.uuid + ": " + e.getMessage());
            }
        });
    }

    public void addItem(String item) {
        if (!this.items.contains(item)) {
            this.items.add(item);
            this.saveItemsAsync();
        }
    }

    public void removeItem(String item) {
        if (this.items.remove(item)) {
            this.saveItemsAsync();
        }
    }

    public void toggleItem(String item) {
        if (this.items.contains(item)) {
            this.removeItem(item);
        } else {
            this.addItem(item);
        }
    }

    public void addPotion(String potionKey) {
        if (!this.potions.contains(potionKey)) {
            this.potions.add(potionKey);
            this.saveItemsAsync();
        }
    }

    public void removePotion(String potionKey) {
        if (this.potions.remove(potionKey)) {
            this.saveItemsAsync();
        }
    }

    public void togglePotion(String potionKey) {
        if (this.potions.contains(potionKey)) {
            this.removePotion(potionKey);
        } else {
            this.addPotion(potionKey);
        }
    }

    private void saveItemsAsync() {
        Bukkit.getScheduler().runTaskAsynchronously((Plugin)this.plugin, () -> {
            Database database = this.database;
            synchronized (database) {
                String joinedItems = String.join((CharSequence)",", this.items);
                String joinedPotions = String.join((CharSequence)",", this.potions);
                HashMap<String, Object> data = new HashMap<String, Object>();
                data.put("items", joinedItems);
                data.put("potions", joinedPotions);
                data.put("status", this.autoBuyEnabled);
                this.database.insertOrUpdate("autobuy", this.uuid, data);
            }
        });
    }

    public void loadFromDatabaseSync() {
        if (this.loaded) return;
        
        List loadedItems = this.database.get("autobuy", this.uuid, "items, potions", rs -> {
            try {
                String str = rs.getString("items");
                return str != null && !str.isEmpty() ? Arrays.asList(str.split(",")) : new ArrayList();
            }
            catch (Exception e) {
                return new ArrayList();
            }
        });
        List loadedPotions = this.database.get("autobuy", this.uuid, "potions", rs -> {
            try {
                String str = rs.getString("potions");
                return str != null && !str.isEmpty() ? Arrays.asList(str.split(",")) : new ArrayList();
            }
            catch (Exception e) {
                return new ArrayList();
            }
        });
        Boolean loadedStatus = this.database.get("autobuy", this.uuid, "status", rs -> {
            try {
                return rs.getBoolean("status");
            }
            catch (Exception e) {
                return false;
            }
        });
        
        if (loadedItems != null) {
            this.items.clear();
            this.items.addAll(loadedItems);
        }
        if (loadedPotions != null) {
            this.potions.clear();
            this.potions.addAll(loadedPotions);
        }
        this.autoBuyEnabled = loadedStatus != null && loadedStatus != false;
        this.loaded = true;
    }
    
    public void loadFromDatabase(Runnable onFinish) {
        List loadedItems = this.database.get("autobuy", this.uuid, "items, potions", rs -> {
            try {
                String str = rs.getString("items");
                return str != null && !str.isEmpty() ? Arrays.asList(str.split(",")) : new ArrayList();
            }
            catch (Exception e) {
                e.printStackTrace();
                return new ArrayList();
            }
        });
        List loadedPotions = this.database.get("autobuy", this.uuid, "potions", rs -> {
            try {
                String str = rs.getString("potions");
                return str != null && !str.isEmpty() ? Arrays.asList(str.split(",")) : new ArrayList();
            }
            catch (Exception e) {
                e.printStackTrace();
                return new ArrayList();
            }
        });
        Boolean loadedStatus = this.database.get("autobuy", this.uuid, "status", rs -> {
            try {
                return rs.getBoolean("status");
            }
            catch (Exception e) {
                return false;
            }
        });
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> {
            if (loadedItems != null) {
                this.items.clear();
                this.items.addAll(loadedItems);
            }
            if (loadedPotions != null) {
                this.potions.clear();
                this.potions.addAll(loadedPotions);
            }
            this.autoBuyEnabled = loadedStatus != null && loadedStatus != false;
            this.loaded = true; // Отмечаем, что данные загружены
            onFinish.run();
        });
    }

    @Generated
    public UUID getUuid() {
        return this.uuid;
    }

    @Generated
    public boolean isAutoBuyEnabled() {
        return this.autoBuyEnabled;
    }
}
