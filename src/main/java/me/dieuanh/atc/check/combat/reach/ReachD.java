package me.dieuanh.atc.check.combat.reach;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Reach", type = "D", category = CheckCategory.COMBAT, description = "Interpolated reach")
public class ReachD extends CombatCheck {

    public ReachD(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var cd = data.getCombatData();
        if (cd.getLastReach() <= 0) return;
        double reach = cd.getLastReach();
        int ping = data.getPing();
        double maxReach = 3.1 + (ping * 0.0008) + (20.0 / plugin.getTpsUtil().getTps() - 1.0) * 0.15;
        if (reach > maxReach) {
            if (!canBuffer()) fail(data, String.format("reach=%.2f max=%.2f ping=%d", reach, maxReach, ping));
        }
    }
}
