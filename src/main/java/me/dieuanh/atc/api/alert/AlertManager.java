package me.dieuanh.atc.api.alert;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.util.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AlertManager {
    private final DieuAnhATC plugin;
    private final Set<UUID> alertsEnabled = ConcurrentHashMap.newKeySet();

    public AlertManager(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    public boolean toggleAlerts(Player player) {
        UUID uuid = player.getUniqueId();
        if (alertsEnabled.contains(uuid)) {
            alertsEnabled.remove(uuid);
            return false;
        } else {
            alertsEnabled.add(uuid);
            return true;
        }
    }

    public boolean hasAlerts(UUID uuid) {
        return alertsEnabled.contains(uuid);
    }

    public void sendChat(PlayerData data, Check check, double vl, String debug) {
        if (!plugin.getConfigManager().isAlertsEnabled()) return;

        String format = plugin.getConfigManager().isVerbose()
                ? plugin.getConfigManager().getVerboseFormat()
                : plugin.getConfigManager().getAlertFormat();

        String message = applyPlaceholders(format, data, check, vl, debug);
        Component component = ColorUtil.component(message);

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (!staff.hasPermission("atc.alerts")) continue;
            PlayerData staffData = plugin.getPlayerDataManager().get(staff.getUniqueId());
            if (staffData != null && staffData.isAlertsEnabled()) {
                staff.sendMessage(component);
            }
        }
    }

    public void sendActionbar(PlayerData data, Check check, double vl) {
        if (!plugin.getConfigManager().isAlertsEnabled()) return;
        String format = plugin.getConfigManager().getActionbarFormat();
        String message = applyPlaceholders(format, data, check, vl, "");
        Component component = ColorUtil.component(message);

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (!staff.hasPermission("atc.alerts")) continue;
            PlayerData staffData = plugin.getPlayerDataManager().get(staff.getUniqueId());
            if (staffData != null && staffData.isAlertsEnabled()) {
                staff.sendActionBar(component);
            }
        }
    }

    public void sendConsole(PlayerData data, Check check, double vl, String debug) {
        plugin.getLogger().warning(String.format(
            "[ALERT] %s failed %s (x%.0f) %s",
            data.getName(), check.getFullName(), vl, debug
        ));
    }

    private String applyPlaceholders(String format, PlayerData data, Check check, double vl, String debug) {
        return format
                .replace("%prefix%", plugin.getConfigManager().getPrefix())
                .replace("%player%", data.getName())
                .replace("%check%", check.getFullName())
                .replace("%vl%", String.format("%.0f", vl))
                .replace("%debug%", debug);
    }
}
