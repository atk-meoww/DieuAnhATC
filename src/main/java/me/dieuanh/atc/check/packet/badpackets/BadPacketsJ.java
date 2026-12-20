package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientEnchantItem;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * BadPackets J — Invalid enchantment slot.
 * ENCHANT_ITEM chỉ nhận slot 0, 1, 2 (3 lựa chọn enchant).
 * Giá trị ngoài range này là packet giả mạo.
 */
@CheckInfo(name = "BadPackets", type = "J", category = CheckCategory.PACKET,
        description = "Enchant slot out of range (0-2)")
public class BadPacketsJ extends PacketCheck {

    public BadPacketsJ(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.ENCHANT_ITEM) return;
        try {
            var wrapper = new WrapperPlayClientEnchantItem(event);
            int ench = wrapper.getEnchantmentIndex();
            if (ench < 0 || ench > 2) {
                fail(data, "enchantSlot=" + ench);
            }
        } catch (Exception e) {
            fail(data, "invalidEnchantPacket");
        }
    }
}
