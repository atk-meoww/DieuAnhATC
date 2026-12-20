package me.dieuanh.atc.check.movement.nofall;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;
@CheckInfo(name = "NoFall", type = "A", category = CheckCategory.MOVEMENT, description = "Ground spoof for fall damage bypass")
public class NoFallA extends MovementCheck {
    private int fallingTicks = 0;
    public NoFallA(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.getAllowFlight() || p.isGliding()) return;
        if (md.getDeltaY() < -0.08) fallingTicks++;
        else fallingTicks = 0;
        if (fallingTicks > 3 && md.isOnGround() && !md.isServerOnGround()) {
            if (!canBuffer()) fail(data, String.format("falling=%d clientGround=true serverGround=false", fallingTicks));
        }
    }
}
