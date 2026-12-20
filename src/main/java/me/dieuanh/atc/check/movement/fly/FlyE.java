package me.dieuanh.atc.check.movement.fly;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Fly", type = "E", category = CheckCategory.MOVEMENT, description = "Vertical acceleration anomaly")
public class FlyE extends MovementCheck {

    public FlyE(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.getAllowFlight() || p.isGliding()) return;
        if (md.getAirTicks() < 5 || md.getVelocityTicks() < 20) return;
        double accelY = md.getDeltaY() - md.getLastDeltaY();
        if (accelY > 0.1) {
            if (!canBuffer()) fail(data, String.format("upAccel=%.4f airTicks=%d", accelY, md.getAirTicks()));
        }
    }
}
