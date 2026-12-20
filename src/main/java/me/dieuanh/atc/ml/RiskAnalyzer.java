package me.dieuanh.atc.ml;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.data.PlayerData;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Statistical risk scoring engine with warm-up period.
 * Returns -1 (insufficient data) until both warmup-samples AND warmup-seconds are met.
 */
public class RiskAnalyzer {
    private final DieuAnhATC plugin;
    private final Map<UUID, PlayerRiskProfile> profiles = new ConcurrentHashMap<>();

    public RiskAnalyzer(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    public void recordViolation(PlayerData data, Check check) {
        profiles.computeIfAbsent(data.getUuid(), k -> new PlayerRiskProfile())
                .addViolation(check.getCategory(), check.getVl());
    }

    /**
     * @return -1 if warmup not complete, 0-100 risk score otherwise.
     */
    public int calculateRiskScore(PlayerData data) {
        int warmupSamples = plugin.getConfigManager().getChecksConfig().getWarmupSamples();
        int warmupSeconds = plugin.getConfigManager().getChecksConfig().getWarmupSeconds();

        if (data.getTotalSamples() < warmupSamples) return -1;

        long secondsSinceJoin = (System.currentTimeMillis() - data.getJoinTime()) / 1000;
        if (secondsSinceJoin < warmupSeconds) return -1;

        var profile = profiles.get(data.getUuid());
        if (profile == null || profile.isEmpty()) return 0;

        double combatScore   = categoryScore(data, CheckCategory.COMBAT)   * 0.30;
        double movementScore = categoryScore(data, CheckCategory.MOVEMENT) * 0.25;
        double aimScore      = aimSpecificScore(data)                      * 0.20;
        double espScore      = categoryScore(data, CheckCategory.ESP)      * 0.15;
        double worldScore    = categoryScore(data, CheckCategory.WORLD)    * 0.10;

        double composite = combatScore + movementScore + aimScore + espScore + worldScore;
        return (int) Math.min(100, Math.max(0, composite));
    }

    private double categoryScore(PlayerData data, CheckCategory category) {
        double totalVl = 0;
        int count = 0;
        for (Check check : data.getChecks()) {
            if (check.getCategory() == category && check.getVl() > 0) {
                totalVl += check.getVl();
                count++;
            }
        }
        if (count == 0) return 0;
        double avgVl = totalVl / count;
        return Math.min(100, (avgVl / 50.0) * 100.0);
    }

    private double aimSpecificScore(PlayerData data) {
        double score = 0;
        for (Check check : data.getChecks()) {
            String name = check.getName();
            if (name.contains("AimAssist") || name.contains("KillAura")) {
                score += check.getVl() * 2;
            }
        }
        return Math.min(100, score);
    }

    public String getRiskLabel(int score) {
        if (score < 0)  return "WARMING UP";
        if (score <= 30) return "LEGIT";
        if (score <= 60) return "SUSPICIOUS";
        if (score <= 80) return "HIGH RISK";
        return "CHEATER";
    }

    public String getRiskEmoji(int score) {
        if (score < 0)  return "⏳";
        if (score <= 30) return "🟢";
        if (score <= 60) return "🟡";
        return "🔴";
    }

    public void removePlayer(UUID uuid) { profiles.remove(uuid); }

    public static class PlayerRiskProfile {
        private final Map<CheckCategory, List<Double>> history = new EnumMap<>(CheckCategory.class);

        public void addViolation(CheckCategory cat, double vl) {
            history.computeIfAbsent(cat, k -> new ArrayList<>()).add(vl);
        }

        public boolean isEmpty() { return history.isEmpty(); }
    }
}
