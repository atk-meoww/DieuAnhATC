package me.dieuanh.atc.check.movement.speed;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Speed", type = "B", category = CheckCategory.MOVEMENT, description = "Air speed limit")
public class SpeedB extends MovementCheck {
    public SpeedB(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.isOnGround()) return;
        double deltaXZ = Math.sqrt(md.getDeltaX() * md.getDeltaX() + md.getDeltaZ() * md.getDeltaZ());
        double maxAirSpeed = 0.36 * getTpsCompensation() + getPingCompensation(data);
        if (md.getVelocityTicks() < 20) maxAirSpeed += Math.abs(md.getVelocityX()) + Math.abs(md.getVelocityZ());
        if (deltaXZ > maxAirSpeed) {
            if (!canBuffer()) fail(data, String.format("air=%.3f max=%.3f", deltaXZ, maxAirSpeed));
        }
    }
}
