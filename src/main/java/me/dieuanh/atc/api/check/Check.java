package me.dieuanh.atc.api.check;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.buffer.Buffer;
import me.dieuanh.atc.api.event.CheckFailEvent;
import me.dieuanh.atc.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public abstract class Check {

    protected final DieuAnhATC plugin;
    protected final String name;
    protected final String type;
    protected final CheckCategory category;

    protected double vl = 0;
    protected Buffer buffer;
    protected long lastFailTime = 0;
    protected long cooldownMs = 500;

    private boolean enabled;
    private double maxVl;
    private double punishVl;
    private double decayRate;
    private long decayInterval;

    protected Check(DieuAnhATC plugin) {
        this.plugin = plugin;

        CheckInfo info = getClass().getAnnotation(CheckInfo.class);
        if (info != null) {
            this.name = info.name();
            this.type = info.type();
            this.category = info.category();
        } else {
            this.name = "Unknown";
            this.type = "A";
            this.category = CheckCategory.PLAYER;
        }

        loadConfig();

        var cc = plugin.getConfigManager().getChecksConfig();
        this.buffer = new Buffer(
                cc.getBufferSize(name, type),
                cc.getBufferDecay(name, type)
        );
    }

    public void loadConfig() {
        var cc = plugin.getConfigManager().getChecksConfig();
        this.enabled = cc.isEnabled(name, type);
        this.maxVl = cc.getMaxVl(name, type);
        this.punishVl = cc.getPunishVl(name, type);
        this.decayRate = cc.getDecayRate(name, type);
        this.decayInterval = cc.getDecayInterval(name, type);
    }

    protected void fail(PlayerData data, String debug) {
        if (!enabled) return;

        Player player = data.getPlayer();
        if (player == null || !player.isOnline()) return;
        if (player.hasPermission("atc.bypass")) return;

        long now = System.currentTimeMillis();
        if (now - lastFailTime < cooldownMs) return;
        lastFailTime = now;

        if (data.isExempt()) return;

        vl = Math.min(vl + 1, maxVl);

        CheckFailEvent event = new CheckFailEvent(player, this, vl, debug);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        plugin.getViolationManager().handleViolation(data, this, debug);
        plugin.getEvidenceCollector().collect(data, this, debug);
        plugin.getRiskAnalyzer().recordViolation(data, this);
    }

    protected void fail(PlayerData data, String debug, double vlIncrement) {
        if (!enabled) return;

        Player player = data.getPlayer();
        if (player == null || !player.isOnline()) return;
        if (player.hasPermission("atc.bypass")) return;

        long now = System.currentTimeMillis();
        if (now - lastFailTime < cooldownMs) return;
        lastFailTime = now;

        if (data.isExempt()) return;

        vl = Math.min(vl + vlIncrement, maxVl);

        CheckFailEvent event = new CheckFailEvent(player, this, vl, debug);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        plugin.getViolationManager().handleViolation(data, this, debug);
        plugin.getEvidenceCollector().collect(data, this, debug);
        plugin.getRiskAnalyzer().recordViolation(data, this);
    }

    protected boolean canBuffer() {
        return buffer.increment() < buffer.getMaxSize();
    }

    public void decay() {
        if (vl > 0) {
            vl = Math.max(0, vl - decayRate);
            buffer.decay();
        }
    }

    public String getFullName() { return name + " " + type; }
    public String getName() { return name; }
    public String getType() { return type; }
    public CheckCategory getCategory() { return category; }
    public double getVl() { return vl; }
    public void setVl(double vl) { this.vl = vl; }
    public boolean isEnabled() { return enabled; }
    public double getPunishVl() { return punishVl; }
    public double getMaxVl() { return maxVl; }
    public double getDecayRate() { return decayRate; }
    public long getDecayInterval() { return decayInterval; }
    public Buffer getBuffer() { return buffer; }
}
