package me.dieuanh.atc.check.movement.highjump;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "HighJump", type = "A", category = CheckCategory.MOVEMENT, description = "Illegal jump height")
public class HighJumpA extends MovementCheck {

    public HighJumpA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.isGliding()) return;
        if (md.getVelocityTicks() < 15) return;
        if (md.getDeltaY() > 0.42 + 0.1 && md.isLastOnGround() && !md.isOnGround()) {
            double maxJump = 0.42 + (p.getPotionEffect(org.bukkit.potion.PotionEffectType.JUMP_BOOST) != null
                ? (p.getPotionEffect(org.bukkit.potion.PotionEffectType.JUMP_BOOST).getAmplifier() + 1) * 0.1 : 0);
            maxJump += getPingCompensation(data);
            if (md.getDeltaY() > maxJump + 0.05) {
                if (!canBuffer()) fail(data, String.format("jumpH=%.3f max=%.3f", md.getDeltaY(), maxJump));
            }
        }
    }
}
