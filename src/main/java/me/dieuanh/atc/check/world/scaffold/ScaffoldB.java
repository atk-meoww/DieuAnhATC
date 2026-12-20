package me.dieuanh.atc.check.world.scaffold;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Scaffold", type = "B", category = CheckCategory.WORLD, description = "Impossible block angle")
public class ScaffoldB extends PacketCheck {

    public ScaffoldB(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.getLastBlockPlaceTime() == 0) return;
        long since = System.currentTimeMillis() - md.getLastBlockPlaceTime();
        if (since > 100) return;
        if (md.getPitch() < 70) {
            if (!canBuffer()) fail(data, String.format("scaffoldAngle pitch=%.1f", md.getPitch()));
        }
    }
}
