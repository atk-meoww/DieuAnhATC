package me.dieuanh.atc.check.world.fastplace;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "FastPlace", type = "A", category = CheckCategory.WORLD, description = "Block place rate")
public class FastPlaceA extends PacketCheck {

    public FastPlaceA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        long now = System.currentTimeMillis();
        long diff = now - md.getLastBlockPlaceTime();
        if (diff > 0 && diff < 50) {
            if (!canBuffer()) fail(data, String.format("placeRate=%dms", diff));
        }
    }
}
