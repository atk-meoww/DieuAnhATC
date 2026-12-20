package me.dieuanh.atc.check.combat.criticals;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Criticals", type = "C", category = CheckCategory.COMBAT, description = "Repeated critical pattern")
public class CriticalsC extends CombatCheck {

    public CriticalsC(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var cd = data.getCombatData();
        var md = data.getMovementData();
        if (cd.getAttackCount() < 5) return;
        if (!md.isOnGround() && md.getAirTicks() == 1 && md.getDeltaY() > 0) {
            if (!canBuffer()) fail(data, String.format("alwaysCrit attacks=%d air=%d", cd.getAttackCount(), md.getAirTicks()));
        }
    }
}
