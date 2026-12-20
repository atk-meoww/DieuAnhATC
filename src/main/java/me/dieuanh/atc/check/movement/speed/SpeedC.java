package me.dieuanh.atc.check.movement.speed;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;
@CheckInfo(name = "Speed", type = "C", category = CheckCategory.MOVEMENT, description = "Speed prediction")
public class SpeedC extends MovementCheck {
    private double lastDeltaXZ = 0;
    public SpeedC(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        double deltaXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ());
        if (deltaXZ < 0.05) { lastDeltaXZ = deltaXZ; return; }
        double accel = Math.abs(deltaXZ - lastDeltaXZ);
        double maxAccel = 0.15 * getTpsCompensation() + getPingCompensation(data);
        if (md.getVelocityTicks() < 10) maxAccel += 0.5;
        if (accel > maxAccel && md.isOnGround()) {
            if (!canBuffer()) fail(data, String.format("accel=%.3f max=%.3f", accel, maxAccel));
        }
        lastDeltaXZ = deltaXZ;
    }
}
