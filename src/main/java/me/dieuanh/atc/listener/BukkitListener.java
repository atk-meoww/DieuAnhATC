package me.dieuanh.atc.listener;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.data.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;

public class BukkitListener implements Listener {
    private final DieuAnhATC plugin;

    public BukkitListener(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVehicleEnter(VehicleEnterEvent event) {
        if (event.getEntered() instanceof Player player) {
            PlayerData data = plugin.getPlayerDataManager().get(player.getUniqueId());
            if (data != null) data.setInVehicle(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVehicleExit(VehicleExitEvent event) {
        if (event.getExited() instanceof Player player) {
            PlayerData data = plugin.getPlayerDataManager().get(player.getUniqueId());
            if (data != null) data.setInVehicle(false);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        PlayerData data = plugin.getPlayerDataManager().get(event.getEntity().getUniqueId());
        if (data != null) {
            data.setLastRespawnTime(System.currentTimeMillis());
        }
    }

    /**
     * Totem pop event — records timing for AutoTotem detection.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onTotemPop(EntityResurrectEvent event) {
        if (event.getEntity() instanceof Player player) {
            PlayerData data = plugin.getPlayerDataManager().get(player.getUniqueId());
            if (data != null) {
                data.getCombatData().setLastTotemPopTime(System.currentTimeMillis());
            }
        }
    }
}
