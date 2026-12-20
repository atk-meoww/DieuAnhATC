package me.dieuanh.atc.check.world.scaffold;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Scaffold", type = "F", category = CheckCategory.WORLD, description = "Constant place timing")
public class ScaffoldF extends PacketCheck {

    public ScaffoldF(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (md.getLastBlockPlaceTime() == 0) return;
    }
}
