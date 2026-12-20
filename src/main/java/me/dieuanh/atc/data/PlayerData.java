package me.dieuanh.atc.data;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.data.processor.RotationData;
import org.bukkit.entity.Player;

import java.util.*;

public class PlayerData {
    private final UUID uuid;
    private final String name;
    private Player player;

    private final CombatData combatData = new CombatData();
    private final MovementData movementData = new MovementData();
    private final ClickData clickData = new ClickData();
    private final RotationData rotationData = new RotationData();

    private final List<Check> checks = new ArrayList<>();

    private long joinTime;
    private long lastTeleportTime;
    private long lastRespawnTime;
    private long lastWorldChangeTime;
    private boolean inVehicle;

    private boolean alertsEnabled = false;
    private UUID debugTarget = null;

    private int totalSamples = 0;

    public PlayerData(Player player, DieuAnhATC plugin) {
        this.uuid = player.getUniqueId();
        this.name = player.getName();
        this.player = player;
        this.joinTime = System.currentTimeMillis();
        this.lastTeleportTime = joinTime;

        this.checks.addAll(plugin.getCheckManager().createChecks(this));
    }

    public boolean isExempt() {
        long now = System.currentTimeMillis();
        var plugin = DieuAnhATC.getInstance();
        var config = plugin.getConfigManager();
        int teleportGrace = config.getTeleportGraceTicks() * 50;
        int respawnGrace = config.getRespawnGraceTicks() * 50;
        int worldChangeGrace = config.getWorldChangeGraceTicks() * 50;

        if (now - lastTeleportTime < teleportGrace) return true;
        if (now - lastRespawnTime < respawnGrace) return true;
        if (now - lastWorldChangeTime < worldChangeGrace) return true;
        if (inVehicle) return true;

        double tps = plugin.getTpsUtil().getTps();
        if (tps < config.getTpsThreshold()) return true;

        return false;
    }

    public int getPing() {
        return player != null && player.isOnline() ? player.getPing() : 0;
    }

    public void incrementSamples() { totalSamples++; }
    public int getTotalSamples() { return totalSamples; }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    public CombatData getCombatData() { return combatData; }
    public MovementData getMovementData() { return movementData; }
    public ClickData getClickData() { return clickData; }
    public RotationData getRotationData() { return rotationData; }
    public List<Check> getChecks() { return checks; }
    public long getJoinTime() { return joinTime; }
    public void setLastTeleportTime(long t) { this.lastTeleportTime = t; }
    public void setLastRespawnTime(long t) { this.lastRespawnTime = t; }
    public void setLastWorldChangeTime(long t) { this.lastWorldChangeTime = t; }
    public boolean isInVehicle() { return inVehicle; }
    public void setInVehicle(boolean v) { this.inVehicle = v; }
    public boolean isAlertsEnabled() { return alertsEnabled; }
    public void setAlertsEnabled(boolean a) { this.alertsEnabled = a; }
    public UUID getDebugTarget() { return debugTarget; }
    public void setDebugTarget(UUID t) { this.debugTarget = t; }

    @SuppressWarnings("unchecked")
    public <T extends Check> T getCheck(Class<T> clazz) {
        for (Check c : checks) {
            if (clazz.isInstance(c)) return (T) c;
        }
        return null;
    }
}
