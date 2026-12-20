package me.dieuanh.atc.check.world.scaffold;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Scaffold", type = "E", category = CheckCategory.WORLD, description = "Rotation snap to block")
public class ScaffoldE extends PacketCheck {

    public ScaffoldE(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.getLastBlockPlaceTime() == 0) return;
        long since = System.currentTimeMillis() - md.getLastBlockPlaceTime();
        if (since > 100) return;
        float yawDiff = Math.abs(md.getDeltaYaw());
        if (yawDiff > 30 && md.getPitch() > 75) {
            if (!canBuffer()) fail(data, String.format("scaffoldSnap yaw=%.1f", yawDiff));
        }
    }
}
