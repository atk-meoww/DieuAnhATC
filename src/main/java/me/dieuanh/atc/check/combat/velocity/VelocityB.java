package me.dieuanh.atc.check.combat.velocity;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Velocity", type = "B", category = CheckCategory.COMBAT, description = "Horizontal velocity check")
public class VelocityB extends CombatCheck {

    public VelocityB(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.getVelocityTicks() < 1 || md.getVelocityTicks() > 5) return;
        double expectedXZ = Math.sqrt(md.getVelocityX()*md.getVelocityX() + md.getVelocityZ()*md.getVelocityZ());
        double actualXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX() + md.getDeltaZ()*md.getDeltaZ());
        if (expectedXZ > 0.1) {
            double ratio = actualXZ / expectedXZ;
            if (ratio < 0.6) {
                if (!canBuffer()) fail(data, String.format("hVel ratio=%.2f exp=%.3f act=%.3f", ratio, expectedXZ, actualXZ));
            }
        }
    }
}
