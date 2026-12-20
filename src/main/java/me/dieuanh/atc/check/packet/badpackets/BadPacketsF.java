package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientEntityAction;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * BadPackets F — Entity action không hợp lệ.
 * ENTITY_ACTION chứa action enum; null hoặc exception khi đọc = packet lạ.
 */
@CheckInfo(name = "BadPackets", type = "F", category = CheckCategory.PACKET,
        description = "Invalid entity action value")
public class BadPacketsF extends PacketCheck {

    public BadPacketsF(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.ENTITY_ACTION) return;
        try {
            var wrapper = new WrapperPlayClientEntityAction(event);
            if (wrapper.getAction() == null) {
                fail(data, "nullEntityAction");
            }
        } catch (Exception e) {
            fail(data, "invalidEntityAction=" + e.getClass().getSimpleName());
        }
    }
}
