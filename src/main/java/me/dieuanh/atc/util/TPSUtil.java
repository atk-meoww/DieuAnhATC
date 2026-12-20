package me.dieuanh.atc.util;

import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;

public class TPSUtil {
    private final long[] tickTimestamps = new long[100];
    private int tickIndex = 0;
    private double tps = 20.0;

    public TPSUtil(Plugin plugin) {
        plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(plugin, task -> {
            tickTimestamps[tickIndex % tickTimestamps.length] = System.currentTimeMillis();
            tickIndex++;
            if (tickIndex >= 2) {
                int samples = Math.min(tickIndex, tickTimestamps.length);
                long oldest = tickTimestamps[(tickIndex - samples) % tickTimestamps.length];
                long newest = tickTimestamps[(tickIndex - 1) % tickTimestamps.length];
                long elapsed = newest - oldest;
                if (elapsed > 0) {
                    tps = Math.min(20.0, (samples - 1) * 1000.0 / elapsed);
                }
            }
        }, 1, 1);
    }

    public double getTps() {
        return tps;
    }
}
