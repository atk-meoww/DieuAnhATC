package me.dieuanh.atc.api.violation;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ViolationManager {
    private final DieuAnhATC plugin;

    public ViolationManager(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    public void handleViolation(PlayerData data, Check check, String debug) {
        Player player = data.getPlayer();
        if (player == null) return;

        double vl = check.getVl();
        String world = player.getWorld().getName();
        double x = player.getLocation().getX();
        double y = player.getLocation().getY();
        double z = player.getLocation().getZ();

        Violation violation = new Violation(
            data.getUuid(), data.getName(),
            check.getName(), check.getType(),
            vl, debug, System.currentTimeMillis(),
            world, x, y, z
        );

        plugin.getDatabaseManager().insertViolation(violation);

        var cfg = plugin.getConfigManager();

        if (vl >= cfg.getMinVlActionbar()) {
            plugin.getAlertManager().sendActionbar(data, check, vl);
        }
        if (vl >= cfg.getMinVlConsole()) {
            plugin.getAlertManager().sendConsole(data, check, vl, debug);
        }
        if (vl >= cfg.getMinVlChat()) {
            plugin.getAlertManager().sendChat(data, check, vl, debug);
        }
        if (vl >= cfg.getMinVlDiscord()) {
            plugin.getDiscordManager().sendAlert(data, check, vl, debug);
        }

        if (cfg.isPunishmentsEnabled() && check.getPunishVl() > 0 && vl >= check.getPunishVl()) {
            plugin.getPunishmentManager().punish(data, check);
        }
    }

    /** Called periodically to decay VL on all online players' checks. */
    public void tickDecay() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerData data = plugin.getPlayerDataManager().get(player.getUniqueId());
            if (data == null) continue;
            for (Check check : data.getChecks()) {
                check.decay();
            }
        }
    }
}
