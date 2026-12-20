package me.dieuanh.atc.check.movement.timer;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;
@CheckInfo(name = "Timer", type = "A", category = CheckCategory.MOVEMENT, description = "Packet rate validation")
public class TimerA extends MovementCheck {
    public TimerA(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        long now = System.currentTimeMillis();
        long elapsed = now - md.getLastPacketTime();
        if (elapsed <= 0) return;
        int packetCount = md.getPacketCount();
        if (packetCount > 22) {
            double compensation = getTpsCompensation();
            int maxPackets = (int)(22 * compensation);
            if (packetCount > maxPackets) {
                if (!canBuffer()) fail(data, String.format("packets=%d max=%d", packetCount, maxPackets));
            }
        }
    }
}
