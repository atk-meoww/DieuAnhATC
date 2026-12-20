package me.dieuanh.atc.check.player.inventorymove;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "InventoryMove", type = "A", category = CheckCategory.PLAYER, description = "Moving while in inventory")
public class InventoryMoveA extends PacketCheck {

    public InventoryMoveA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var md = data.getMovementData();
        if (!md.isInventoryOpen()) return;
        double deltaXZ = Math.sqrt(md.getDeltaX()*md.getDeltaX()+md.getDeltaZ()*md.getDeltaZ());
        if (deltaXZ > 0.15) {
            if (!canBuffer()) fail(data, String.format("invMove speed=%.3f", deltaXZ));
        }
    }
}
