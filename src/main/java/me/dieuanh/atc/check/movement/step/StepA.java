package me.dieuanh.atc.check.movement.step;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.config.Settings;
import me.dieuanh.atc.data.PlayerData;
@CheckInfo(name = "Step", type = "A", category = CheckCategory.MOVEMENT, description = "Illegal step height")
public class StepA extends MovementCheck {
    public StepA(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.getAllowFlight() || p.isInsideVehicle()) return;
        if (md.getVelocityTicks() < 10) return;
        double deltaY = md.getDeltaY();
        if (deltaY > Settings.MAX_STEP_HEIGHT && md.isLastOnGround() && md.isOnGround()) {
            if (!canBuffer()) fail(data, String.format("stepH=%.3f max=%.1f", deltaY, Settings.MAX_STEP_HEIGHT));
        }
    }
}
