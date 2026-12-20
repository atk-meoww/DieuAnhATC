package me.dieuanh.atc.check.combat.killaura;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "KillAura", type = "H", category = CheckCategory.COMBAT, description = "Impossible hit-vector angle")
public class KillAuraH extends CombatCheck {

    public KillAuraH(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var cd = data.getCombatData();
        var md = data.getMovementData();
        if (cd.getLastAttackedEntity() == null) return;
        var target = cd.getLastAttackedEntity();
        var p = data.getPlayer();
        if (p == null || target.isDead()) return;
        double dx = target.getLocation().getX() - p.getLocation().getX();
        double dz = target.getLocation().getZ() - p.getLocation().getZ();
        float expectedYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float diff = Math.abs(me.dieuanh.atc.util.MathUtil.wrapAngle180(md.getYaw() - expectedYaw));
        if (diff > 90) {
            if (!canBuffer()) fail(data, String.format("hitAngle=%.1f", diff));
        }
    }
}
