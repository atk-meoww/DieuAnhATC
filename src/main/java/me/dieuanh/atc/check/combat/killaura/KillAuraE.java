package me.dieuanh.atc.check.combat.killaura;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "KillAura", type = "E", category = CheckCategory.COMBAT, description = "Multi-aura entity switching")
public class KillAuraE extends CombatCheck {

    public KillAuraE(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var cd = data.getCombatData();
        if (cd.getTargetSwitchCount() > 5) {
            long window = System.currentTimeMillis() - cd.getLastTargetSwitchTime();
            if (window < 500) {
                if (!canBuffer()) fail(data, String.format("switches=%d window=%dms", cd.getTargetSwitchCount(), window));
            }
        }
    }
}
