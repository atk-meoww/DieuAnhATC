package me.dieuanh.atc.check.packet.packetfly;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "PacketFly", type = "A", category = CheckCategory.PACKET, description = "Flight via packet manipulation")
public class PacketFlyA extends PacketCheck {

    public PacketFlyA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.getAllowFlight() || p.isGliding()) return;
        if (md.getAirTicks() > 20 && Math.abs(md.getDeltaY()) < 0.01 && md.getVelocityTicks() > 30) {
            double deltaXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ());
            if (deltaXZ > 0.1) {
                if (!canBuffer()) fail(data, String.format("pktFly air=%d dY=%.4f dXZ=%.3f", md.getAirTicks(), md.getDeltaY(), deltaXZ));
            }
        }
    }
}
