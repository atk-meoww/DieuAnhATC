package me.dieuanh.atc.check.movement.velocity;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;
@CheckInfo(name = "Velocity", type = "A", category = CheckCategory.MOVEMENT, description = "Anti-knockback detection")
public class VelocityA extends MovementCheck {
    public VelocityA(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.getVelocityTicks() < 1 || md.getVelocityTicks() > 5) return;
        double expectedY = md.getVelocityY();
        double actualY = md.getDeltaY();
        if (expectedY > 0.1) {
            double ratio = actualY / expectedY;
            double threshold = 0.7 * (1.0 / getTpsCompensation());
            if (ratio < threshold) {
                if (!canBuffer()) fail(data, String.format("vel ratio=%.2f expected=%.3f actual=%.3f", ratio, expectedY, actualY));
            }
        }
    }
}
