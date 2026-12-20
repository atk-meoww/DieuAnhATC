package me.dieuanh.atc.check.combat.autototem;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * AutoTotem E — Consecutive sub-100ms re-equip streak.
 *
 * Một lần pop nhanh có thể là may mắn. Nhưng 3 lần liên tiếp đều
 * re-equip trong dưới 100ms thì gần như chắc chắn là script.
 * Con người thực tế có reaction time trung bình 200–300ms.
 */
@CheckInfo(name = "AutoTotem", type = "E", category = CheckCategory.COMBAT,
        description = "Consecutive fast re-equip streak")
public class AutoTotemE extends CombatCheck {

    private static final long FAST_THRESHOLD_MS  = 100L;
    private static final int  STREAK_TO_FLAG     = 3;

    private int  fastStreak     = 0;
    private long lastCheckedPop = 0L;

    public AutoTotemE(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null) return;

        long lastPop = data.getCombatData().getLastTotemPopTime();
        if (lastPop <= 0 || lastPop == lastCheckedPop) return;

        var offHand = p.getInventory().getItemInOffHand();
        if (offHand.getType() != org.bukkit.Material.TOTEM_OF_UNDYING) return;

        long diff = System.currentTimeMillis() - lastPop;
        if (diff <= 0 || diff > 300L) return;

        lastCheckedPop = lastPop;

        if (diff < FAST_THRESHOLD_MS) {
            fastStreak++;
            if (fastStreak >= STREAK_TO_FLAG) {
                fail(data, String.format("streak=%d lastSwap=%dms", fastStreak, diff));
                fastStreak = 0;
            }
        } else {
            fastStreak = Math.max(0, fastStreak - 1);
        }
    }
}
