package me.dieuanh.atc.api.check;

public enum CheckCategory {

    COMBAT("Combat"),
    MOVEMENT("Movement"),
    WORLD("World"),
    PLAYER("Player"),
    PACKET("Packet"),
    ESP("ESP"),
    FREECAM("Freecam");

    private final String displayName;

    CheckCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
