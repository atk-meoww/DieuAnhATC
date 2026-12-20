package me.dieuanh.atc.check.player.autoeat;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "AutoEat", type = "A", category = CheckCategory.PLAYER, description = "Automatic eating")
public class AutoEatA extends PacketCheck {

    public AutoEatA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null) return;
        if (p.getFoodLevel() >= 20) return;
    }
}
