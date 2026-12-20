package me.dieuanh.atc.check.world.scaffold;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Scaffold", type = "C", category = CheckCategory.WORLD, description = "Sprint scaffolding")
public class ScaffoldC extends PacketCheck {

    public ScaffoldC(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null) return;
        var md = data.getMovementData();
        if (md.getLastBlockPlaceTime() == 0) return;
        long since = System.currentTimeMillis() - md.getLastBlockPlaceTime();
        if (since > 100) return;
        if (p.isSprinting() && !md.isOnGround()) {
            if (!canBuffer()) fail(data, "sprintScaffold");
        }
    }
}
