package me.dieuanh.atc.check.movement.fly;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;
@CheckInfo(name = "Fly", type = "B", category = CheckCategory.MOVEMENT, description = "Gravity compliance")
public class FlyB extends MovementCheck {
    public FlyB(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.getAllowFlight() || p.isGliding() || p.isInsideVehicle()) return;
        if (md.getAirTicks() < 10 || md.getVelocityTicks() < 20) return;
        double deltaY = md.getDeltaY();
        double lastDeltaY = md.getLastDeltaY();
        double predicted = (lastDeltaY - 0.08) * 0.98;
        double diff = Math.abs(deltaY - predicted);
        double tolerance = 0.05 * getTpsCompensation() + getPingCompensation(data);
        if (diff > tolerance && md.getAirTicks() > 5) {
            if (!canBuffer()) fail(data, String.format("grav diff=%.4f pred=%.4f actual=%.4f", diff, predicted, deltaY));
        }
    }
}
