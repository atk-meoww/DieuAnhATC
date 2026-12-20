package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "BadPackets", type = "M", category = CheckCategory.PACKET, description = "Too many packets per tick")
public class BadPacketsM extends PacketCheck {

    public BadPacketsM(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.getPacketCount() > 50) {
            if (!canBuffer()) fail(data, String.format("packetFlood=%d", md.getPacketCount()));
        }
    }
}
