package me.dieuanh.atc.check.combat.autocrystal;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "AutoCrystal", type = "A", category = CheckCategory.COMBAT, description = "Crystal place-break speed")
public class AutoCrystalA extends CombatCheck {

    public AutoCrystalA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var cd = data.getCombatData();
        long now = System.currentTimeMillis();
        long diff = now - cd.getLastCrystalPlaceTime();
        if (cd.getLastCrystalBreakTime() > cd.getLastCrystalPlaceTime() && diff < 50 && diff > 0) {
            if (!canBuffer()) fail(data, String.format("crystalSpeed=%dms", diff));
        }
    }
}
