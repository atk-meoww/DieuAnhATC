package me.dieuanh.atc.check.movement.fly;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;
@CheckInfo(name = "Fly", type = "A", category = CheckCategory.MOVEMENT, description = "Vertical motion validation")
public class FlyA extends MovementCheck {
    public FlyA(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.getAllowFlight() || p.isGliding()) return;
        double deltaY = md.getDeltaY();
        if (deltaY > 0.42 + getPingCompensation(data) * 2 && md.getAirTicks() > 5
            && md.getVelocityTicks() > 20) {
            if (!canBuffer()) fail(data, String.format("deltaY=%.3f air=%d", deltaY, md.getAirTicks()));
        }
    }
}
