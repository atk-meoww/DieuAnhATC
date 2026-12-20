package me.dieuanh.atc.check.movement;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.data.PlayerData;

/**
 * Base class for all movement checks.
 */
public abstract class MovementCheck extends Check {
    protected MovementCheck(DieuAnhATC plugin) {
        super(plugin);
    }

    /**
     * Called on each movement packet.
     */
    public abstract void handle(PlayerData data, PacketReceiveEvent event);

    /**
     * @return Ping compensation factor: adds tolerance based on player latency.
     */
    protected double getPingCompensation(PlayerData data) {
        if (!plugin.getConfigManager().isPingCompensation()) return 0;
        return data.getPing() * 0.001;
    }

    /**
     * @return TPS compensation factor: relaxes thresholds when TPS drops.
     */
    protected double getTpsCompensation() {
        if (!plugin.getConfigManager().isTpsCompensation()) return 1.0;
        double tps = plugin.getTpsUtil().getTps();
        return Math.max(1.0, 20.0 / tps);
    }
}
