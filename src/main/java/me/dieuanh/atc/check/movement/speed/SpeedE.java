package me.dieuanh.atc.check.movement.speed;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Speed", type = "E", category = CheckCategory.MOVEMENT, description = "Strafe optimization")
public class SpeedE extends MovementCheck {

    public SpeedE(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        double deltaXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ());
        if (deltaXZ < 0.1) return;
        var p = data.getPlayer();
        if (p == null || p.isFlying()) return;
        double moveAngle = Math.toDegrees(Math.atan2(md.getDeltaZ(), md.getDeltaX()));
        double yawAngle = (md.getYaw() + 90) % 360;
        double diff = Math.abs(moveAngle - yawAngle);
        if (diff > 180) diff = 360 - diff;
        if (Math.abs(diff - 45) < 0.5 && deltaXZ > 0.25) {
            if (!canBuffer()) fail(data, String.format("perfectStrafe angle=%.2f speed=%.3f", diff, deltaXZ));
        }
    }
}
