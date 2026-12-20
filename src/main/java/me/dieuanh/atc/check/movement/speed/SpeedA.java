package me.dieuanh.atc.check.movement.speed;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.config.Settings;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Speed", type = "A", category = CheckCategory.MOVEMENT, description = "Horizontal speed check")
public class SpeedA extends MovementCheck {
    public SpeedA(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        double deltaXZ = Math.sqrt(md.getDeltaX() * md.getDeltaX() + md.getDeltaZ() * md.getDeltaZ());
        if (deltaXZ == 0) return;

        double maxSpeed = Settings.BASE_WALK_SPEED;
        var player = data.getPlayer();
        if (player == null) return;
        if (player.isSprinting()) maxSpeed *= Settings.SPRINT_MODIFIER;
        if (player.isSneaking()) maxSpeed *= Settings.SNEAK_MODIFIER;
        maxSpeed *= (1 + player.getWalkSpeed());
        maxSpeed *= getTpsCompensation();
        maxSpeed += getPingCompensation(data);
        maxSpeed += 0.05;

        if (deltaXZ > maxSpeed && md.isOnGround()) {
            if (!canBuffer()) {
                fail(data, String.format("speed=%.3f max=%.3f", deltaXZ, maxSpeed));
            }
        }
    }
}
