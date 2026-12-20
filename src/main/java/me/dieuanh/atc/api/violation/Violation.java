package me.dieuanh.atc.api.violation;

import java.util.UUID;

public record Violation(
        UUID playerUuid,
        String playerName,
        String checkName,
        String checkType,
        double vl,
        String debug,
        long timestamp,
        String world,
        double x,
        double y,
        double z
) {

    public String getFullCheckName() {
        return checkName + " " + checkType;
    }

    public String getLocationString() {
        return String.format("%.1f, %.1f, %.1f in %s", x, y, z, world);
    }
}
