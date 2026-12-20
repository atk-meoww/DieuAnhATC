package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientChatMessage;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * BadPackets T — Invalid chat message length.
 *
 * Vanilla Minecraft giới hạn chat ở 256 ký tự. Gửi message dài hơn
 * có thể trigger lag hoặc memory issues ở một số plugin.
 */
@CheckInfo(name = "BadPackets", type = "T", category = CheckCategory.PACKET,
        description = "Chat message exceeds max length")
public class BadPacketsT extends PacketCheck {

    private static final int MAX_CHAT_LENGTH = 256;

    public BadPacketsT(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.CHAT_MESSAGE) return;
        try {
            var wrapper = new WrapperPlayClientChatMessage(event);
            String msg = wrapper.getMessage();
            if (msg != null && msg.length() > MAX_CHAT_LENGTH) {
                fail(data, String.format("chatLen=%d max=%d", msg.length(), MAX_CHAT_LENGTH));
            }
        } catch (Exception ignored) {}
    }
}
