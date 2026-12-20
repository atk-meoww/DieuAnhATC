package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientVehicleMove;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * BadPackets O — Vehicle move với tọa độ NaN/Infinite.
 * Gửi NaN trong VEHICLE_MOVE có thể gây crash hoặc bypass collision.
 */
@CheckInfo(name = "BadPackets", type = "O", category = CheckCategory.PACKET,
        description = "Vehicle move with NaN/Infinite coordinates")
public class BadPacketsO extends PacketCheck {

    public BadPacketsO(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.VEHICLE_MOVE) return;
        try {
            var wrapper = new WrapperPlayClientVehicleMove(event);
            double x = wrapper.getX(), y = wrapper.getY(), z = wrapper.getZ();
            if (Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z)
                    || Double.isInfinite(x) || Double.isInfinite(y) || Double.isInfinite(z)) {
                fail(data, String.format("vehicleNaN x=%.3f y=%.3f z=%.3f", x, y, z));
            }
        } catch (Exception ignored) {}
    }
}
