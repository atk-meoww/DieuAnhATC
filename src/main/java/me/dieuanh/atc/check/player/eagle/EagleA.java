package me.dieuanh.atc.check.player.eagle;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "Eagle", type = "A", category = CheckCategory.PLAYER, description = "Edge-sneak bridging macro")
public class EagleA extends PacketCheck {

    public EagleA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        var p = data.getPlayer();
        if (p == null || p.isFlying()) return;
        if (!p.isSneaking()) return;
        double deltaXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ());
        if (deltaXZ < 0.01 && !md.isOnGround() && md.isLastOnGround()) {
            if (!canBuffer()) fail(data, "edgeSneak bridging pattern");
        }
    }
}
