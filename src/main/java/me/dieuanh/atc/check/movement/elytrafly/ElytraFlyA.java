package me.dieuanh.atc.check.movement.elytrafly;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "ElytraFly", type = "A", category = CheckCategory.MOVEMENT, description = "Elytra speed exploit")
public class ElytraFlyA extends MovementCheck {

    public ElytraFlyA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null || !p.isGliding()) return;
        var md = data.getMovementData();
        double speed = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaY()*md.getDeltaY()+md.getDeltaZ()*md.getDeltaZ());
        double maxSpeed = 3.5 * getTpsCompensation();
        if (speed > maxSpeed) {
            if (!canBuffer()) fail(data, String.format("elytraSpeed=%.2f max=%.2f", speed, maxSpeed));
        }
    }
}
