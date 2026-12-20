package me.dieuanh.atc.config;

import org.bukkit.configuration.file.YamlConfiguration;

import java.util.Map;

/**
 * Wrapper around checks.yml providing typed accessors.
 * Maps CheckInfo.name() to YAML category paths.
 */
public class ChecksConfig {
    private final YamlConfiguration config;

    private static final Map<String, String> CHECK_PATH_MAP = Map.ofEntries(
        Map.entry("KillAura",       "combat.killaura"),
        Map.entry("Reach",          "combat.reach"),
        Map.entry("AutoClicker",    "combat.autoclicker"),
        Map.entry("AimAssist",      "combat.aimassist"),
        Map.entry("Velocity",       "combat.velocity"),
        Map.entry("Criticals",      "combat.criticals"),
        Map.entry("AutoTotem",      "combat.autototem"),
        Map.entry("AutoCrystal",    "combat.autocrystal"),
        Map.entry("Speed",          "movement.speed"),
        Map.entry("Fly",            "movement.fly"),
        Map.entry("LongJump",       "movement.longjump"),
        Map.entry("HighJump",       "movement.highjump"),
        Map.entry("Step",           "movement.step"),
        Map.entry("NoSlow",         "movement.noslow"),
        Map.entry("Jesus",          "movement.jesus"),
        Map.entry("Spider",         "movement.spider"),
        Map.entry("Glide",          "movement.glide"),
        Map.entry("ElytraFly",      "movement.elytrafly"),
        Map.entry("Timer",          "movement.timer"),
        Map.entry("NoFall",         "movement.nofall"),
        Map.entry("Scaffold",       "world.scaffold"),
        Map.entry("FastPlace",      "world.fastplace"),
        Map.entry("FastBreak",      "world.fastbreak"),
        Map.entry("Nuker",          "world.nuker"),
        Map.entry("InventoryMove",  "player.inventorymove"),
        Map.entry("AutoArmor",      "player.autoarmor"),
        Map.entry("AutoEat",        "player.autoeat"),
        Map.entry("AutoFish",       "player.autofish"),
        Map.entry("Eagle",          "player.eagle"),
        Map.entry("BadPackets",     "packet.badpackets"),
        Map.entry("Blink",          "packet.blink"),
        Map.entry("PacketFly",      "packet.packetfly"),
        Map.entry("PingSpoof",      "packet.pingspoof"),
        Map.entry("Disabler",       "packet.disabler")
    );

    public ChecksConfig(YamlConfiguration config) {
        this.config = config;
    }

    private String path(String name, String type) {
        String base = CHECK_PATH_MAP.getOrDefault(name, "player." + name.toLowerCase());
        return base + "." + type.toLowerCase();
    }

    public boolean isEnabled(String name, String type) {
        return config.getBoolean(path(name, type) + ".enabled", true);
    }

    public double getMaxVl(String name, String type) {
        return config.getDouble(path(name, type) + ".max-vl", 100);
    }

    public double getPunishVl(String name, String type) {
        return config.getDouble(path(name, type) + ".punish-vl", 80);
    }

    public double getDecayRate(String name, String type) {
        return config.getDouble(path(name, type) + ".decay-rate", 1.0);
    }

    public long getDecayInterval(String name, String type) {
        return config.getLong(path(name, type) + ".decay-interval", 600);
    }

    public int getBufferSize(String name, String type) {
        return config.getInt(path(name, type) + ".buffer-size", 5);
    }

    public double getBufferDecay(String name, String type) {
        return config.getDouble(path(name, type) + ".buffer-decay", 0.5);
    }

    public int getWarmupSamples() {
        return config.getInt("risk-analyzer.warmup-samples", 150);
    }

    public int getWarmupSeconds() {
        return config.getInt("risk-analyzer.warmup-seconds", 30);
    }
}
