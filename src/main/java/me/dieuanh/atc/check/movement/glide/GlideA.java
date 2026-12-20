package me.dieuanh.atc.check.movement.glide;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Glide", type = "A", category = CheckCategory.MOVEMENT, description = "Slow fall without effect")
public class GlideA extends MovementCheck {

    public GlideA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.isGliding()) return;
        if (p.hasPotionEffect(org.bukkit.potion.PotionEffectType.SLOW_FALLING)) return;
        if (md.getAirTicks() > 10 && md.getDeltaY() < 0 && md.getDeltaY() > -0.05 && md.getVelocityTicks() > 20) {
            if (!canBuffer()) fail(data, String.format("glide dY=%.4f air=%d", md.getDeltaY(), md.getAirTicks()));
        }
    }
}
