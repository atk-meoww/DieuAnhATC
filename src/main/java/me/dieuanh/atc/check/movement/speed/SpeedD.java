package me.dieuanh.atc.check.movement.speed;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;
@CheckInfo(name = "Speed", type = "D", category = CheckCategory.MOVEMENT, description = "Strafe pattern analysis")
public class SpeedD extends MovementCheck {
    public SpeedD(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        double dx = md.getDeltaX(), dz = md.getDeltaZ();
        double ldx = md.getLastDeltaX(), ldz = md.getLastDeltaZ();
        if (Math.abs(dx) < 0.01 && Math.abs(dz) < 0.01) return;
        double angle = Math.atan2(dz, dx) - Math.atan2(ldz, ldx);
        double abruptChange = Math.abs(Math.toDegrees(angle));
        if (abruptChange > 170 && abruptChange < 190 && !md.isOnGround()) {
            if (!canBuffer()) fail(data, String.format("strafe=%.1f°", abruptChange));
        }
    }
}
