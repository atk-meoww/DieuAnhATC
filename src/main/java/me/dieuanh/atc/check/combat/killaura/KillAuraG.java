package me.dieuanh.atc.check.combat.killaura;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "KillAura", type = "G", category = CheckCategory.COMBAT, description = "Attack while using item")
public class KillAuraG extends CombatCheck {

    public KillAuraG(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null) return;
        var cd = data.getCombatData();
        if (cd.getLastAttackTime() == 0) return;
        long since = System.currentTimeMillis() - cd.getLastAttackTime();
        if (since > 100) return;
        if (p.isBlocking() || p.getActiveItem() != null) {
            if (!canBuffer()) fail(data, "attacking while blocking/using item");
        }
    }
}
