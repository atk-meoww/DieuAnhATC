package me.dieuanh.atc.check.combat.aimassist;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "AimAssist", type = "D", category = CheckCategory.COMBAT, description = "Snap-back detection")
public class AimAssistD extends CombatCheck {

    public AimAssistD(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        float dYaw = md.getDeltaYaw();
        float ldYaw = md.getLastDeltaYaw();
        if (Math.abs(dYaw) > 10 && Math.abs(ldYaw) > 10) {
            if ((dYaw > 0 && ldYaw < 0) || (dYaw < 0 && ldYaw > 0)) {
                float diff = Math.abs(Math.abs(dYaw) - Math.abs(ldYaw));
                if (diff < 2) {
                    if (!canBuffer()) fail(data, String.format("snapBack yaw=%.1f last=%.1f diff=%.2f", dYaw, ldYaw, diff));
                }
            }
        }
    }
}
