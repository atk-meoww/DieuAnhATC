package me.dieuanh.atc.check.world.scaffold;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Scaffold", type = "D", category = CheckCategory.WORLD, description = "Tower scaffold")
public class ScaffoldD extends PacketCheck {

    public ScaffoldD(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.getLastBlockPlaceTime() == 0) return;
        long since = System.currentTimeMillis() - md.getLastBlockPlaceTime();
        if (since > 200) return;
        if (md.getDeltaY() > 0 && md.getDeltaX() == 0 && md.getDeltaZ() == 0) {
            if (!canBuffer()) fail(data, String.format("tower dY=%.3f", md.getDeltaY()));
        }
    }
}
