package me.dieuanh.atc.check.combat.reach;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Reach", type = "E", category = CheckCategory.COMBAT, description = "Reach consistency analysis")
public class ReachE extends CombatCheck {

    public ReachE(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var cd = data.getCombatData();
        if (cd.getLastReach() <= 0) return;
        double reach = cd.getLastReach();
        if (reach > 3.5) {
            if (!canBuffer()) fail(data, String.format("hardReach=%.2f", reach));
        }
    }
}
