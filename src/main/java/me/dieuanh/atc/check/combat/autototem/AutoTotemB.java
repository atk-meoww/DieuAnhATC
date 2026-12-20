package me.dieuanh.atc.check.combat.autototem;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

@CheckInfo(name = "AutoTotem", type = "B", category = CheckCategory.COMBAT, description = "Totem swap while fighting")
public class AutoTotemB extends CombatCheck {

    public AutoTotemB(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null) return;
        var cd = data.getCombatData();
        long timeSinceAttack = System.currentTimeMillis() - cd.getLastAttackTime();
        if (timeSinceAttack > 500) return;
        long timeSinceTotemPop = System.currentTimeMillis() - cd.getLastTotemPopTime();
        if (timeSinceTotemPop > 0 && timeSinceTotemPop < 100) {
            var offHand = p.getInventory().getItemInOffHand();
            if (offHand.getType() == org.bukkit.Material.TOTEM_OF_UNDYING) {
                if (!canBuffer()) fail(data, String.format("totemInCombat reequip=%dms", timeSinceTotemPop));
            }
        }
    }
}
