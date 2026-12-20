package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "BadPackets", type = "D", category = CheckCategory.PACKET, description = "Invalid ground state")
public class BadPacketsD extends PacketCheck {

    public BadPacketsD(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.isOnGround() && md.getDeltaY() > 0.5) {
            if (!canBuffer()) fail(data, String.format("groundUp dY=%.3f", md.getDeltaY()));
        }
    }
}
