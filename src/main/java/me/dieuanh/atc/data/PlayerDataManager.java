package me.dieuanh.atc.data;

import me.dieuanh.atc.DieuAnhATC;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDataManager {
    private final Map<UUID, PlayerData> dataMap = new ConcurrentHashMap<>();
    private final DieuAnhATC plugin;

    public PlayerDataManager(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    /**
     * Create and register a new PlayerData for the given player.
     * If data already exists for this player, it is replaced.
     *
     * @param player the player to create data for
     * @return the newly created PlayerData
     */
    public PlayerData create(Player player) {
        PlayerData data = new PlayerData(player, plugin);
        dataMap.put(player.getUniqueId(), data);
        return data;
    }

    /**
     * Remove and return the PlayerData for the given UUID.
     *
     * @param uuid the player UUID
     * @return the removed PlayerData, or null if not present
     */
    public PlayerData remove(UUID uuid) {
        return dataMap.remove(uuid);
    }

    /**
     * Get the PlayerData for the given UUID.
     *
     * @param uuid the player UUID
     * @return the PlayerData, or null if not present
     */
    public PlayerData get(UUID uuid) {
        return dataMap.get(uuid);
    }

    /**
     * Check if data exists for the given UUID.
     *
     * @param uuid the player UUID
     * @return true if data exists
     */
    public boolean has(UUID uuid) {
        return dataMap.containsKey(uuid);
    }

    /**
     * Get all registered PlayerData instances.
     *
     * @return an unmodifiable view of all player data
     */
    public Collection<PlayerData> getAll() {
        return dataMap.values();
    }

    /**
     * Get the current player count.
     *
     * @return the number of tracked players
     */
    public int size() {
        return dataMap.size();
    }

    /**
     * Clear all player data. Called on plugin shutdown.
     */
    public void clear() {
        dataMap.clear();
    }
}
