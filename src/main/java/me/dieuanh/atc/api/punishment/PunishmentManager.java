package me.dieuanh.atc.api.punishment;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.event.PlayerPunishEvent;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.util.CaseIdUtil;
import me.dieuanh.atc.util.ColorUtil;
import me.dieuanh.atc.util.FoliaUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

public class PunishmentManager {
    private final DieuAnhATC plugin;

    public PunishmentManager(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    public void punish(PlayerData data, Check check) {
        if (check.getCategory() == CheckCategory.FREECAM) return;
        if (check.getPunishVl() <= 0) return;

        Player player = data.getPlayer();
        if (player == null || !player.isOnline()) return;

        String caseId = CaseIdUtil.generate();

        PlayerPunishEvent event = new PlayerPunishEvent(player, check, PunishmentType.KICK, caseId);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        var punishCfg = plugin.getConfigManager().getPunishmentsConfig();
        double vl = check.getVl();

        String checkNameLower = check.getName().toLowerCase();
        var overrides = punishCfg.getConfigurationSection("overrides." + checkNameLower + ".actions");
        if (overrides != null && overrides.getKeys(false).isEmpty()) return;

        var defaultActions = punishCfg.getConfigurationSection("default.actions");
        if (defaultActions == null) return;

        String bestType = null;
        String bestDuration = null;
        int bestThreshold = 0;

        for (String key : defaultActions.getKeys(false)) {
            try {
                int threshold = Integer.parseInt(key);
                if (vl >= threshold && threshold > bestThreshold) {
                    bestThreshold = threshold;
                    bestType = punishCfg.getString("default.actions." + key + ".type", "KICK");
                    bestDuration = punishCfg.getString("default.actions." + key + ".duration", "");
                }
            } catch (NumberFormatException ignored) {}
        }

        if (bestType == null) return;

        PunishmentType type;
        try { type = PunishmentType.valueOf(bestType); }
        catch (IllegalArgumentException e) { type = PunishmentType.KICK; }

        Punishment punishment = new Punishment(
            data.getUuid(), data.getName(), check.getFullName(),
            type, caseId, System.currentTimeMillis(), bestDuration != null ? bestDuration : ""
        );
        plugin.getDatabaseManager().insertPunishment(punishment);

        plugin.getLogger().warning("━━━━━━━━━━━━━━━━━━━━━━━━━━");
        plugin.getLogger().warning("DIEUANH ATC ALERT");
        plugin.getLogger().warning("ID " + caseId);
        plugin.getLogger().warning("OFFENDER " + data.getName());
        plugin.getLogger().warning("ACTION " + type.name());
        plugin.getLogger().warning("CHECK " + check.getFullName());
        plugin.getLogger().warning("VL " + String.format("%.0f", vl));
        plugin.getLogger().warning("━━━━━━━━━━━━━━━━━━━━━━━━━━");

        final PunishmentType finalType = type;
        FoliaUtil.runEntityTask(plugin, player, () -> {
            if (finalType == PunishmentType.BAN) {
                executeBan(player, check, caseId);
            } else {
                executeKick(player, check, vl);
            }
        });
    }

    private void executeKick(Player player, Check check, double vl) {
        List<String> lines = plugin.getConfigManager().getKickScreen();
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(ColorUtil.translateLegacy(
                line.replace("%check%", check.getFullName())
                    .replace("%vl%", String.format("%.0f", vl))
            )).append("\n");
        }
        player.kick(ColorUtil.component(sb.toString()));
    }

    private void executeBan(Player player, Check check, String caseId) {
        List<String> lines = plugin.getConfigManager().getBanScreen();
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(ColorUtil.translateLegacy(
                line.replace("%check%", check.getFullName())
                    .replace("%case_id%", caseId)
            )).append("\n");
        }
        player.ban(sb.toString(), (java.util.Date) null, "DieuAnh ATC");
        player.kick(ColorUtil.component(sb.toString()));
    }
}
