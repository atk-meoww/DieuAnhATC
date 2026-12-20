package me.dieuanh.atc.check.combat.killaura;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "KillAura", type = "F", category = CheckCategory.COMBAT, description = "Post-hit rotation snap")
public class KillAuraF extends CombatCheck {

    public KillAuraF(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var cd = data.getCombatData();
        var md = data.getMovementData();
        if (cd.getLastAttackTime() == 0) return;
        long since = System.currentTimeMillis() - cd.getLastAttackTime();
        if (since > 50 || since < 1) return;
        float yawDiff = Math.abs(md.getDeltaYaw());
        float pitchDiff = Math.abs(md.getDeltaPitch());
        if (yawDiff > 35 && pitchDiff > 20) {
            if (!canBuffer()) fail(data, String.format("postSnap yaw=%.1f pitch=%.1f", yawDiff, pitchDiff));
        }
    }
}
