package me.dieuanh.atc.check.world.scaffold;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Scaffold", type = "H", category = CheckCategory.WORLD, description = "Expand scaffold range")
public class ScaffoldH extends PacketCheck {

    public ScaffoldH(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || md.getLastBlockPlaceTime() == 0) return;
        long since = System.currentTimeMillis() - md.getLastBlockPlaceTime();
        if (since > 100) return;
        if (md.getPitch() > 70 && !md.isOnGround()) {
            double deltaXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ());
            if (deltaXZ > 0.3) {
                if (!canBuffer()) fail(data, String.format("expandScaffold speed=%.3f", deltaXZ));
            }
        }
    }
}
