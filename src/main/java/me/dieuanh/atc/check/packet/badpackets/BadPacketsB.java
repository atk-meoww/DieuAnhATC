package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "BadPackets", type = "B", category = CheckCategory.PACKET, description = "Invalid yaw value")
public class BadPacketsB extends PacketCheck {

    public BadPacketsB(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (Float.isNaN(md.getYaw()) || Float.isInfinite(md.getYaw())) {
            fail(data, "invalidYaw=" + md.getYaw());
        }
    }
}
