package me.dieuanh.atc.config;

public final class Settings {
    public static final String PLUGIN_NAME = "DieuAnhATC";
    public static final String PLUGIN_PREFIX = "&dDieuAnh ATC";
    public static final String VERSION = "1.0.0";
    public static final String APPEAL_URL = "discord.gg/dieuanh";

    public static final double DEFAULT_MAX_VL = 100.0;
    public static final double DEFAULT_PUNISH_VL = 80.0;
    public static final double DEFAULT_DECAY_RATE = 1.0;
    public static final long DEFAULT_DECAY_INTERVAL = 600;
    public static final int DEFAULT_BUFFER_SIZE = 5;
    public static final double DEFAULT_BUFFER_DECAY = 0.5;

    public static final double BASE_WALK_SPEED = 0.2873;
    public static final double SPRINT_MODIFIER = 1.3;
    public static final double SNEAK_MODIFIER = 0.3;
    public static final double GRAVITY = 0.08;
    public static final double JUMP_VELOCITY = 0.42;
    public static final double MAX_STEP_HEIGHT = 0.6;
    public static final double BASE_REACH = 3.0;

    private Settings() {}
}
