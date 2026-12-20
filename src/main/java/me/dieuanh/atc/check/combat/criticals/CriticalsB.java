package me.dieuanh.atc.check.combat.criticals;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Criticals", type = "B", category = CheckCategory.COMBAT, description = "Packet critical")
public class CriticalsB extends CombatCheck {

    public CriticalsB(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var cd = data.getCombatData();
        var md = data.getMovementData();
        if (cd.getLastAttackTime() == 0) return;
        long since = System.currentTimeMillis() - cd.getLastAttackTime();
        if (since > 50) return;
        if (md.getDeltaY() == 0 && !md.isOnGround() && md.isLastOnGround()) {
            if (!canBuffer()) fail(data, "zeroMotion crit packet");
        }
    }
}
