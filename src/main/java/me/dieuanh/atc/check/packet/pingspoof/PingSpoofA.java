package me.dieuanh.atc.check.packet.pingspoof;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "PingSpoof", type = "A", category = CheckCategory.PACKET, description = "Artificial ping manipulation")
public class PingSpoofA extends PacketCheck {

    public PingSpoofA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null) return;
        int ping = p.getPing();
        var md = data.getMovementData();
        long now = System.currentTimeMillis();
        long packetDelay = now - md.getLastPacketTime();
        if (ping > 500 && packetDelay < 50) {
            if (!canBuffer()) fail(data, String.format("pingSpoof reported=%d actual=%dms", ping, packetDelay));
        }
    }
}
