package me.dieuanh.atc.check.combat.aimassist;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "AimAssist", type = "C", category = CheckCategory.COMBAT, description = "Cinematic aim detection")
public class AimAssistC extends CombatCheck {

    public AimAssistC(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        float dYaw = Math.abs(md.getDeltaYaw());
        float dPitch = Math.abs(md.getDeltaPitch());
        if (dYaw < 0.5 && dPitch < 0.5) return;
        float lastDYaw = Math.abs(md.getLastDeltaYaw());
        float lastDPitch = Math.abs(md.getLastDeltaPitch());
        double accelYaw = Math.abs(dYaw - lastDYaw);
        double accelPitch = Math.abs(dPitch - lastDPitch);
        if (accelYaw < 0.01 && accelPitch < 0.01 && dYaw > 2 && dPitch > 1) {
            if (!canBuffer()) fail(data, String.format("constAccel yaw=%.3f pitch=%.3f", accelYaw, accelPitch));
        }
    }
}
