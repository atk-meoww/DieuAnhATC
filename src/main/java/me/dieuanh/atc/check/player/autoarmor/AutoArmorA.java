package me.dieuanh.atc.check.player.autoarmor;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "AutoArmor", type = "A", category = CheckCategory.PLAYER, description = "Instant armor equip")
public class AutoArmorA extends PacketCheck {

    public AutoArmorA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
    }
}
