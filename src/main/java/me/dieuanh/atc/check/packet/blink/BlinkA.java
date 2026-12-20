package me.dieuanh.atc.check.packet.blink;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Blink", type = "A", category = CheckCategory.PACKET, description = "Packet delay (blink/lag switch)")
public class BlinkA extends PacketCheck {

    public BlinkA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        long now = System.currentTimeMillis();
        long lastPacket = md.getLastPacketTime();
        if (lastPacket > 0) {
            long delay = now - lastPacket;
            if (delay > 1000 && delay < 30000) {
                double deltaXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ());
                if (deltaXZ > 0.5) {
                    if (!canBuffer()) fail(data, String.format("blink=%dms move=%.2f", delay, deltaXZ));
                }
            }
        }
    }
}
