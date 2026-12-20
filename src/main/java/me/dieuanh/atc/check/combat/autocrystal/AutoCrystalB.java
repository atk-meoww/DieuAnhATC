package me.dieuanh.atc.check.combat.autocrystal;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "AutoCrystal", type = "B", category = CheckCategory.COMBAT, description = "Crystal rotation snap")
public class AutoCrystalB extends CombatCheck {

    public AutoCrystalB(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var cd = data.getCombatData();
        var md = data.getMovementData();
        if (cd.getLastCrystalPlaceTime() == 0) return;
        long since = System.currentTimeMillis() - cd.getLastCrystalPlaceTime();
        if (since > 200) return;
        float dYaw = Math.abs(md.getDeltaYaw());
        float dPitch = Math.abs(md.getDeltaPitch());
        if (dYaw > 30 || dPitch > 30) {
            if (!canBuffer()) fail(data, String.format("crystalSnap yaw=%.1f pitch=%.1f", dYaw, dPitch));
        }
    }
}
