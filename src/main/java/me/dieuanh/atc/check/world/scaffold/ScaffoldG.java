package me.dieuanh.atc.check.world.scaffold;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Scaffold", type = "G", category = CheckCategory.WORLD, description = "Diagonal scaffold")
public class ScaffoldG extends PacketCheck {

    public ScaffoldG(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.getLastBlockPlaceTime() == 0) return;
        long since = System.currentTimeMillis() - md.getLastBlockPlaceTime();
        if (since > 100) return;
        double dx = Math.abs(md.getDeltaX());
        double dz = Math.abs(md.getDeltaZ());
        if (dx > 0.1 && dz > 0.1 && !md.isOnGround()) {
            double ratio = Math.min(dx, dz) / Math.max(dx, dz);
            if (ratio > 0.8) {
                if (!canBuffer()) fail(data, String.format("diagScaffold ratio=%.2f", ratio));
            }
        }
    }
}
