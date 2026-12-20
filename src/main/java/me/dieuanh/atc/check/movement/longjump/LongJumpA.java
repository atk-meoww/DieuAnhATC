package me.dieuanh.atc.check.movement.longjump;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "LongJump", type = "A", category = CheckCategory.MOVEMENT, description = "Illegal jump distance")
public class LongJumpA extends MovementCheck {

    public LongJumpA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.isGliding()) return;
        if (!md.isOnGround() && md.isLastOnGround()) return;
        if (md.isOnGround() && !md.isLastOnGround() && md.getAirTicks() > 3) {
            double distXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ()) * md.getAirTicks();
            double maxDist = 5.0 * getTpsCompensation() + getPingCompensation(data);
            if (distXZ > maxDist) {
                if (!canBuffer()) fail(data, String.format("jumpDist=%.2f max=%.2f", distXZ, maxDist));
            }
        }
    }
}
