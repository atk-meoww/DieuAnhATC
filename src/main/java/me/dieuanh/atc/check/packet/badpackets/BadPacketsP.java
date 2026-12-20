package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientSteerVehicle;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * BadPackets P — Steer vehicle với giá trị sideways/forward ngoài range.
 * Vanilla chỉ gửi -1, 0, hoặc 1. Giá trị > 1 là exploit (speed boost).
 */
@CheckInfo(name = "BadPackets", type = "P", category = CheckCategory.PACKET,
        description = "Steer vehicle input out of range [-1, 1]")
public class BadPacketsP extends PacketCheck {

    private static final float MAX_INPUT = 1.1f;

    public BadPacketsP(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.STEER_VEHICLE) return;
        try {
            var wrapper = new WrapperPlayClientSteerVehicle(event);
            float side = wrapper.getSideways();
            float fwd  = wrapper.getForward();
            if (Math.abs(side) > MAX_INPUT || Math.abs(fwd) > MAX_INPUT) {
                fail(data, String.format("steerOOB side=%.2f fwd=%.2f", side, fwd));
            }
        } catch (Exception ignored) {}
    }
}
