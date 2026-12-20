package me.dieuanh.atc.check.movement.fly;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Fly", type = "F", category = CheckCategory.MOVEMENT, description = "Creative fly without permission")
public class FlyF extends MovementCheck {

    public FlyF(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null) return;
        if (p.isFlying() && !p.getAllowFlight() && !p.hasPermission("atc.bypass")) {
            fail(data, "flying without allowFlight");
        }
    }
}
