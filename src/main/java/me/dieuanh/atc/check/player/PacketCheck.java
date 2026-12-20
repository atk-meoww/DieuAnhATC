package me.dieuanh.atc.check.player;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.data.PlayerData;

/**
 * Base class for packet-based player checks (BadPackets, InventoryMove, etc).
 */
public abstract class PacketCheck extends Check {
    protected PacketCheck(DieuAnhATC plugin) {
        super(plugin);
    }

    public abstract void handle(PlayerData data, PacketReceiveEvent event);
}
