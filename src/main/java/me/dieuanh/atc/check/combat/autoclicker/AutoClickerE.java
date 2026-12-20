package me.dieuanh.atc.check.combat.autoclicker;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "AutoClicker", type = "E", category = CheckCategory.COMBAT, description = "Double-click pattern")
public class AutoClickerE extends CombatCheck {

    public AutoClickerE(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var clicks = data.getClickData();
        var intervals = clicks.getClickIntervals();
        if (intervals.size() < 10) return;
        int doubles = 0;
        for (int i = 1; i < intervals.size(); i++) {
            if (Math.abs(intervals.get(i) - intervals.get(i-1)) < 3) doubles++;
        }
        double ratio = (double) doubles / intervals.size();
        if (ratio > 0.7) {
            if (!canBuffer()) fail(data, String.format("doubleRatio=%.2f", ratio));
        }
    }
}
