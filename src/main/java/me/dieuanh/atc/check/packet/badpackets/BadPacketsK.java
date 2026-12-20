package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "BadPackets", type = "K", category = CheckCategory.PACKET, description = "Null position packet")
public class BadPacketsK extends PacketCheck {

    public BadPacketsK(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (Double.isNaN(md.getX()) || Double.isNaN(md.getY()) || Double.isNaN(md.getZ())) {
            fail(data, "nanPosition");
        }
    }
}
