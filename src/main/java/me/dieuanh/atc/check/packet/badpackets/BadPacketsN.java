package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientHeldItemChange;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * BadPackets N — Invalid held item slot.
 *
 * HELD_ITEM_CHANGE chỉ nhận slot 0-8 (hotbar). Giá trị ngoài range
 * này là packet không hợp lệ, có thể gây server crash hoặc item exploit.
 */
@CheckInfo(name = "BadPackets", type = "N", category = CheckCategory.PACKET,
        description = "Invalid held item slot")
public class BadPacketsN extends PacketCheck {

    public BadPacketsN(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.HELD_ITEM_CHANGE) return;
        try {
            var wrapper = new WrapperPlayClientHeldItemChange(event);
            int slot = wrapper.getSlot();
            if (slot < 0 || slot > 8) {
                fail(data, String.format("invalidSlot=%d", slot));
            }
        } catch (Exception e) {
            fail(data, "invalidHeldItemPacket");
        }
    }
}
