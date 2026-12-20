package me.dieuanh.atc.check.combat.autototem;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "AutoTotem", type = "A", category = CheckCategory.COMBAT, description = "Instant totem swap")
public class AutoTotemA extends CombatCheck {

    public AutoTotemA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null) return;
        var offHand = p.getInventory().getItemInOffHand();
        if (offHand.getType() != org.bukkit.Material.TOTEM_OF_UNDYING) return;
        long now = System.currentTimeMillis();
        long lastDeath = data.getCombatData().getLastTotemPopTime();
        if (lastDeath > 0) {
            long diff = now - lastDeath;
            if (diff < 50 && diff > 0) {
                if (!canBuffer()) fail(data, String.format("totemSwap=%dms", diff));
            }
        }
    }
}
