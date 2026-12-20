package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "BadPackets", type = "C", category = CheckCategory.PACKET, description = "Duplicate position packet")
public class BadPacketsC extends PacketCheck {

    public BadPacketsC(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.getDeltaX() == 0 && md.getDeltaY() == 0 && md.getDeltaZ() == 0
            && md.getDeltaYaw() == 0 && md.getDeltaPitch() == 0) return;
    }
}
