package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * BadPackets Q — Self-interact.
 *
 * Player gửi INTERACT_ENTITY nhắm vào chính mình (entity ID trùng với
 * entity ID của player). Đây là packet không hợp lệ trong vanilla.
 */
@CheckInfo(name = "BadPackets", type = "Q", category = CheckCategory.PACKET,
        description = "Self-interact packet")
public class BadPacketsQ extends PacketCheck {

    public BadPacketsQ(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.INTERACT_ENTITY) return;
        try {
            var wrapper = new WrapperPlayClientInteractEntity(event);
            var player  = data.getPlayer();
            if (player == null) return;
            if (wrapper.getEntityId() == player.getEntityId()) {
                fail(data, "selfInteract entityId=" + player.getEntityId());
            }
        } catch (Exception ignored) {}
    }
}
