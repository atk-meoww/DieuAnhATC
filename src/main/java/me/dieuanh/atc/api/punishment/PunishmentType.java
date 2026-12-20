package me.dieuanh.atc.api.punishment;

public enum PunishmentType {

    KICK("Kick"),
    BAN("Ban"),
    TEMPBAN("Temp Ban");

    private final String displayName;

    PunishmentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
