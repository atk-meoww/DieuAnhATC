package me.dieuanh.atc.check.movement.fly;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;
@CheckInfo(name = "Fly", type = "C", category = CheckCategory.MOVEMENT, description = "Hover detection")
public class FlyC extends MovementCheck {
    public FlyC(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.getAllowFlight() || p.isGliding()) return;
        if (md.getAirTicks() > 20 && Math.abs(md.getDeltaY()) < 0.005 && md.getVelocityTicks() > 30) {
            if (!canBuffer()) fail(data, String.format("hover airTicks=%d dY=%.4f", md.getAirTicks(), md.getDeltaY()));
        }
    }
}
