package me.dieuanh.atc.discord;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.util.CaseIdUtil;
import org.bukkit.entity.Player;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class DiscordManager {
    private final DieuAnhATC plugin;
    private final AtomicLong lastSendTime = new AtomicLong(0);
    private final AtomicLong sentThisMinute = new AtomicLong(0);
    private long minuteStart = System.currentTimeMillis();

    public DiscordManager(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    public void sendAlert(PlayerData data, Check check, double vl, String debug) {
        var cfg = plugin.getConfigManager().getDiscordConfig();
        if (!cfg.getBoolean("enabled", false)) return;

        long now = System.currentTimeMillis();
        if (now - minuteStart > 60_000) {
            minuteStart = now;
            sentThisMinute.set(0);
        }
        int maxPerMinute = cfg.getInt("rate-limit.max-per-minute", 30);
        if (sentThisMinute.get() >= maxPerMinute) return;

        int cooldownMs = cfg.getInt("rate-limit.cooldown-seconds", 2) * 1000;
        if (now - lastSendTime.get() < cooldownMs) return;

        lastSendTime.set(now);
        sentThisMinute.incrementAndGet();

        Player player = data.getPlayer();
        String title = cfg.getString("embed.title", "🚨 DieuAnh ATC Alert");
        String footer = cfg.getString("embed.footer", "Powered by DieuAnh ATC");

        int color;
        String risk;
        if (vl < 40) { color = cfg.getInt("embed.color-low", 5763719); risk = "🟢 LOW"; }
        else if (vl < 80) { color = cfg.getInt("embed.color-medium", 16776960); risk = "🟡 MEDIUM"; }
        else { color = cfg.getInt("embed.color-high", 15548997); risk = "🔴 HIGH"; }

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("Player", data.getName());
        fields.put("UUID", data.getUuid().toString());
        fields.put("Check", check.getFullName());
        fields.put("VL", String.format("%.0f", vl));
        fields.put("Ping", data.getPing() + "ms");
        fields.put("TPS", String.format("%.1f", plugin.getTpsUtil().getTps()));
        if (player != null) {
            fields.put("World", player.getWorld().getName());
            fields.put("Coordinates", String.format("%.1f %.1f %.1f",
                player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ()));
        }
        fields.put("Risk", risk);
        fields.put("Case ID", CaseIdUtil.generate());

        String webhookUrl = cfg.getString("webhook-url", "");
        String username = cfg.getString("username", "DieuAnh ATC");
        String avatarUrl = cfg.getString("avatar-url", "");

        plugin.getServer().getAsyncScheduler().runNow(plugin, task -> {
            try {
                DiscordWebhook webhook = new DiscordWebhook(webhookUrl, username, avatarUrl);
                webhook.sendEmbed(title, "", color, fields, footer);
            } catch (Exception e) {
                plugin.getLogger().warning("Discord webhook failed: " + e.getMessage());
            }
        });
    }
}
