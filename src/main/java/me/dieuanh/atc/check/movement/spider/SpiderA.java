package me.dieuanh.atc.check.movement.spider;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Spider", type = "A", category = CheckCategory.MOVEMENT, description = "Wall climbing")
public class SpiderA extends MovementCheck {

    public SpiderA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.isClimbing()) return;
        if (md.getDeltaY() > 0.1 && md.getAirTicks() > 5 && md.getVelocityTicks() > 20) {
            double deltaXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ());
            if (deltaXZ < 0.1) {
                if (!canBuffer()) fail(data, String.format("wallClimb dY=%.3f air=%d", md.getDeltaY(), md.getAirTicks()));
            }
        }
    }
}
