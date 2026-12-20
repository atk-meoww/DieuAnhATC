package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * BadPackets G — Invalid block dig status.
 *
 * Gửi trạng thái PLAYER_DIGGING không hợp lệ (status nằm ngoài enum hợp lệ).
 * Exploit có thể gửi giá trị status bất kỳ để trigger server-side bugs.
 */
@CheckInfo(name = "BadPackets", type = "G", category = CheckCategory.PACKET,
        description = "Invalid block dig status")
public class BadPacketsG extends PacketCheck {

    public BadPacketsG(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.PLAYER_DIGGING) return;
        try {
            var wrapper = new WrapperPlayClientPlayerDigging(event);
            var status = wrapper.getAction();
            if (status == null) {
                fail(data, "nullDigStatus");
            }
        } catch (Exception e) {
            fail(data, "invalidDigPacket=" + e.getClass().getSimpleName());
        }
    }
}
