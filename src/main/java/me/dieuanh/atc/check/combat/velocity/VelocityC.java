package me.dieuanh.atc.check.combat.velocity;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Velocity", type = "C", category = CheckCategory.COMBAT, description = "Velocity tick analysis")
public class VelocityC extends CombatCheck {

    public VelocityC(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.getVelocityTicks() != 1) return;
        double totalExpected = Math.abs(md.getVelocityX()) + Math.abs(md.getVelocityY()) + Math.abs(md.getVelocityZ());
        double totalActual = Math.abs(md.getDeltaX()) + Math.abs(md.getDeltaY()) + Math.abs(md.getDeltaZ());
        if (totalExpected > 0.3 && totalActual < totalExpected * 0.3) {
            if (!canBuffer()) fail(data, String.format("velIgnored exp=%.3f act=%.3f", totalExpected, totalActual));
        }
    }
}
