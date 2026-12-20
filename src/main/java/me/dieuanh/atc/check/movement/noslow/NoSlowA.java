package me.dieuanh.atc.check.movement.noslow;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "NoSlow", type = "A", category = CheckCategory.MOVEMENT, description = "Moving at full speed while using item")
public class NoSlowA extends MovementCheck {

    public NoSlowA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null || p.isFlying()) return;
        var md = data.getMovementData();
        if (!p.isBlocking() && p.getActiveItem() == null) return;
        double deltaXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ());
        double maxSlow = 0.2 * 0.2 * getTpsCompensation() + getPingCompensation(data);
        if (deltaXZ > maxSlow && md.isOnGround()) {
            if (!canBuffer()) fail(data, String.format("noSlow speed=%.3f max=%.3f", deltaXZ, maxSlow));
        }
    }
}
