package me.dieuanh.atc.check.combat.autoclicker;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "AutoClicker", type = "F", category = CheckCategory.COMBAT, description = "Butterfly click pattern")
public class AutoClickerF extends CombatCheck {

    public AutoClickerF(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var clicks = data.getClickData();
        double cps = clicks.getCPS(1);
        if (cps < 10) return;
        var intervals = clicks.getClickIntervals();
        if (intervals.size() < 20) return;
        int alternating = 0;
        for (int i = 2; i < intervals.size(); i++) {
            long a = intervals.get(i-2), b = intervals.get(i-1), c = intervals.get(i);
            if ((a < b && b > c) || (a > b && b < c)) alternating++;
        }
        double altRatio = (double) alternating / (intervals.size() - 2);
        if (altRatio > 0.85 && cps > 18) {
            if (!canBuffer()) fail(data, String.format("butterfly alt=%.2f cps=%.1f", altRatio, cps));
        }
    }
}
