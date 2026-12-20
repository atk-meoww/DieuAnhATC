package me.dieuanh.atc.check.movement.speed;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Speed", type = "F", category = CheckCategory.MOVEMENT, description = "Friction bypass")
public class SpeedF extends MovementCheck {

    public SpeedF(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        double deltaXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ());
        double lastXZ = Math.sqrt(md.getLastDeltaX()*md.getLastDeltaX()+md.getLastDeltaZ()*md.getLastDeltaZ());
        if (deltaXZ < 0.1 || lastXZ < 0.1) return;
        if (md.isOnGround() && md.isLastOnGround()) {
            double friction = deltaXZ / lastXZ;
            if (friction > 1.05 && deltaXZ > 0.2) {
                if (!canBuffer()) fail(data, String.format("friction=%.3f speed=%.3f", friction, deltaXZ));
            }
        }
    }
}
