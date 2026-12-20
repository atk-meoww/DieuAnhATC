package me.dieuanh.atc.check.movement.fly;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;
@CheckInfo(name = "Fly", type = "D", category = CheckCategory.MOVEMENT, description = "Spoofed ground flag")
public class FlyD extends MovementCheck {
    public FlyD(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.getAllowFlight()) return;
        if (md.isOnGround() && !md.isServerOnGround() && md.getDeltaY() < -0.1) {
            if (!canBuffer()) fail(data, String.format("spoofGround dY=%.3f", md.getDeltaY()));
        }
    }
}
