package me.dieuanh.atc.command;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.ml.RiskAnalyzer;
import me.dieuanh.atc.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class ATCCommand implements CommandExecutor, TabCompleter {
    private final DieuAnhATC plugin;

    public ATCCommand(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> handleReload(sender);
            case "alerts" -> handleAlerts(sender);
            case "debug" -> handleDebug(sender, args);
            case "info" -> handleInfo(sender, args);
            case "risk" -> handleRisk(sender, args);
            case "version" -> sender.sendMessage(ColorUtil.component(
                plugin.getConfigManager().getPrefix() + " &7v" + plugin.getDescription().getVersion()));
            default -> sendHelp(sender);
        }
        return true;
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("atc.reload")) {
            sender.sendMessage(ColorUtil.component(plugin.getConfigManager().getMessage("no-permission")));
            return;
        }

        List<String> errors = plugin.getConfigManager().reloadAll();
        if (errors.isEmpty()) {
            sender.sendMessage(ColorUtil.component(
                plugin.getConfigManager().getMessage("reload-success")
                    .replace("%prefix%", plugin.getConfigManager().getPrefix())));
        } else {
            for (String error : errors) {
                String msg = plugin.getConfigManager().getMessage("reload-failed")
                    .replace("%prefix%", plugin.getConfigManager().getPrefix())
                    .replace("%file%", error.split(":")[0])
                    .replace("%error%", error);
                sender.sendMessage(ColorUtil.component(msg));
            }
        }
    }

    private void handleAlerts(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command is for players only.");
            return;
        }
        if (!player.hasPermission("atc.alerts")) {
            player.sendMessage(ColorUtil.component(plugin.getConfigManager().getMessage("no-permission")));
            return;
        }

        PlayerData data = plugin.getPlayerDataManager().get(player.getUniqueId());
        if (data != null) {
            data.setAlertsEnabled(!data.isAlertsEnabled());
            String key = data.isAlertsEnabled() ? "alerts-enabled" : "alerts-disabled";
            player.sendMessage(ColorUtil.component(
                plugin.getConfigManager().getMessage(key)
                    .replace("%prefix%", plugin.getConfigManager().getPrefix())));
        }
    }

    private void handleDebug(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (!player.hasPermission("atc.debug")) {
            player.sendMessage(ColorUtil.component(plugin.getConfigManager().getMessage("no-permission")));
            return;
        }

        if (args.length < 2) {
            player.sendMessage(ColorUtil.component(plugin.getConfigManager().getPrefix() + " &7Usage: /atc debug <player>"));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            player.sendMessage(ColorUtil.component(
                plugin.getConfigManager().getMessage("player-not-found")
                    .replace("%prefix%", plugin.getConfigManager().getPrefix())));
            return;
        }

        PlayerData staffData = plugin.getPlayerDataManager().get(player.getUniqueId());
        if (staffData == null) return;

        if (staffData.getDebugTarget() != null && staffData.getDebugTarget().equals(target.getUniqueId())) {
            staffData.setDebugTarget(null);
            player.sendMessage(ColorUtil.component(
                plugin.getConfigManager().getMessage("debug-disabled")
                    .replace("%prefix%", plugin.getConfigManager().getPrefix())
                    .replace("%player%", target.getName())));
        } else {
            staffData.setDebugTarget(target.getUniqueId());
            player.sendMessage(ColorUtil.component(
                plugin.getConfigManager().getMessage("debug-enabled")
                    .replace("%prefix%", plugin.getConfigManager().getPrefix())
                    .replace("%player%", target.getName())));
        }
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (!sender.hasPermission("atc.admin")) {
            sender.sendMessage(ColorUtil.component(plugin.getConfigManager().getMessage("no-permission")));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(ColorUtil.component(plugin.getConfigManager().getPrefix() + " &7Usage: /atc info <player>"));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ColorUtil.component(plugin.getConfigManager().getMessage("player-not-found")
                .replace("%prefix%", plugin.getConfigManager().getPrefix())));
            return;
        }

        PlayerData data = plugin.getPlayerDataManager().get(target.getUniqueId());
        if (data == null) return;

        sender.sendMessage(ColorUtil.component("&8━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        sender.sendMessage(ColorUtil.component("&d&l" + target.getName() + " &7— DieuAnh ATC Info"));
        sender.sendMessage(ColorUtil.component("&8━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        sender.sendMessage(ColorUtil.component("&7Ping: &f" + data.getPing() + "ms"));
        sender.sendMessage(ColorUtil.component("&7Samples: &f" + data.getTotalSamples()));

        int risk = plugin.getRiskAnalyzer().calculateRiskScore(data);
        sender.sendMessage(ColorUtil.component("&7Risk: &f" + plugin.getRiskAnalyzer().getRiskEmoji(risk) + " " +
            (risk < 0 ? "Warming up" : risk + " (" + plugin.getRiskAnalyzer().getRiskLabel(risk) + ")")));

        for (var check : data.getChecks()) {
            if (check.getVl() > 0) {
                sender.sendMessage(ColorUtil.component("  &7" + check.getFullName() + " &8» &fVL " + String.format("%.1f", check.getVl())));
            }
        }
        sender.sendMessage(ColorUtil.component("&8━━━━━━━━━━━━━━━━━━━━━━━━━━"));
    }

    private void handleRisk(CommandSender sender, String[] args) {
        if (!sender.hasPermission("atc.admin")) return;
        if (args.length < 2) {
            sender.sendMessage(ColorUtil.component(plugin.getConfigManager().getPrefix() + " &7Usage: /atc risk <player>"));
            return;
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ColorUtil.component(plugin.getConfigManager().getMessage("player-not-found")
                .replace("%prefix%", plugin.getConfigManager().getPrefix())));
            return;
        }
        PlayerData data = plugin.getPlayerDataManager().get(target.getUniqueId());
        if (data == null) return;
        int score = plugin.getRiskAnalyzer().calculateRiskScore(data);
        sender.sendMessage(ColorUtil.component(plugin.getConfigManager().getPrefix() + " &f" + target.getName() +
            " &7risk: " + plugin.getRiskAnalyzer().getRiskEmoji(score) + " &f" +
            (score < 0 ? "Warming up (" + data.getTotalSamples() + " samples)" : score + "/100")));
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ColorUtil.component("&8━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        sender.sendMessage(ColorUtil.component("&d&lDieuAnh ATC &7Commands"));
        sender.sendMessage(ColorUtil.component("&8━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        sender.sendMessage(ColorUtil.component("&d/atc reload &8— &7Reload configuration"));
        sender.sendMessage(ColorUtil.component("&d/atc alerts &8— &7Toggle alerts"));
        sender.sendMessage(ColorUtil.component("&d/atc debug <player> &8— &7Toggle debug for player"));
        sender.sendMessage(ColorUtil.component("&d/atc info <player> &8— &7View player info"));
        sender.sendMessage(ColorUtil.component("&d/atc risk <player> &8— &7View risk score"));
        sender.sendMessage(ColorUtil.component("&d/atc version &8— &7Show version"));
        sender.sendMessage(ColorUtil.component("&8━━━━━━━━━━━━━━━━━━━━━━━━━━"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            for (String sub : List.of("reload", "alerts", "debug", "info", "risk", "version")) {
                if (sub.startsWith(args[0].toLowerCase())) completions.add(sub);
            }
        } else if (args.length == 2 && List.of("debug", "info", "risk").contains(args[0].toLowerCase())) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(args[1].toLowerCase())) completions.add(p.getName());
            }
        }
        return completions;
    }
}
