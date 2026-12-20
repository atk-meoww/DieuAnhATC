package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "BadPackets", type = "W", category = CheckCategory.PACKET, description = "Invalid resource pack status")
public class BadPacketsW extends PacketCheck {

    public BadPacketsW(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
    }
}
