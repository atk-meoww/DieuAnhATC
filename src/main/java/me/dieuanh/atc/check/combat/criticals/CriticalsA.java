package me.dieuanh.atc.check.combat.criticals;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Criticals", type = "A", category = CheckCategory.COMBAT, description = "Ground critical hit")
public class CriticalsA extends CombatCheck {

    public CriticalsA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var cd = data.getCombatData();
        var md = data.getMovementData();
        if (cd.getLastAttackTime() == 0) return;
        long since = System.currentTimeMillis() - cd.getLastAttackTime();
        if (since > 100) return;
        var p = data.getPlayer();
        if (p == null) return;
        if (!md.isOnGround() && md.isLastOnGround() && md.getDeltaY() > 0 && md.getDeltaY() < 0.1
            && md.getAirTicks() <= 1) {
            if (!canBuffer()) fail(data, String.format("miniJump dY=%.4f", md.getDeltaY()));
        }
    }
}
