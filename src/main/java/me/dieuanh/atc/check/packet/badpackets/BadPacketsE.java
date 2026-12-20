package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientClickWindow;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * BadPackets E — Negative slot trong click-window.
 * Slot âm là packet không hợp lệ, có thể gây item exploit.
 */
@CheckInfo(name = "BadPackets", type = "E", category = CheckCategory.PACKET,
        description = "Negative slot value in click-window")
public class BadPacketsE extends PacketCheck {

    public BadPacketsE(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.CLICK_WINDOW) return;
        try {
            var wrapper = new WrapperPlayClientClickWindow(event);
            int slot = wrapper.getSlot();
            if (slot < -999) {
                fail(data, "negativeSlot=" + slot);
            }
        } catch (Exception ignored) {}
    }
}
