package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "BadPackets", type = "L", category = CheckCategory.PACKET, description = "NaN motion values")
public class BadPacketsL extends PacketCheck {

    public BadPacketsL(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (Double.isNaN(md.getDeltaX()) || Double.isNaN(md.getDeltaY()) || Double.isNaN(md.getDeltaZ())) {
            fail(data, "nanMotion");
        }
    }
}
