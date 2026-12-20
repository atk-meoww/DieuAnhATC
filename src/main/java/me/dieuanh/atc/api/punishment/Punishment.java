package me.dieuanh.atc.api.punishment;

import java.util.UUID;

public record Punishment(
        UUID playerUuid,
        String playerName,
        String checkName,
        PunishmentType type,
        String caseId,
        long timestamp,
        String duration
) {

    public String getFormattedType() {
        return type.getDisplayName();
    }

    public boolean isPermanent() {
        return type == PunishmentType.BAN || duration == null || duration.isEmpty();
    }
}
