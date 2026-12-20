package me.dieuanh.atc.api.evidence;

import org.bukkit.Location;

import java.util.UUID;

public record Evidence(
        String caseId,
        UUID playerUuid,
        String checkName,
        double vl,
        String debug,
        long timestamp,
        Location location,
        int ping,
        double tps
) {

    public String getSummary() {
        return String.format("[%s] VL=%.1f ping=%dms tps=%.1f | %s",
                checkName, vl, ping, tps, debug);
    }
}
