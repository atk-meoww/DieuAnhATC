package me.dieuanh.atc.check.combat.autototem;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

import java.util.LinkedList;

/**
 * AutoTotem C — Swap speed variance.
 *
 * Ghi lại thời gian re-equip totem sau mỗi lần pop.
 * AutoTotem script luôn re-equip trong cùng một khoảng thời gian rất
 * cố định → độ lệch chuẩn (stddev) của các lần swap gần như bằng 0.
 * Con người thực tế có stddev cao hơn nhiều.
 *
 * Cần ít nhất 4 lần pop để tính stddev đủ tin cậy.
 */
@CheckInfo(name = "AutoTotem", type = "C", category = CheckCategory.COMBAT,
        description = "Swap timing variance")
public class AutoTotemC extends CombatCheck {

    private static final int    MIN_SAMPLES        = 4;
    private static final double MAX_STDDEV_MS      = 8.0;
    private static final long   MAX_SWAP_TIME_MS   = 500L;

    private final LinkedList<Long> swapTimes = new LinkedList<>();

    public AutoTotemC(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null) return;

        long lastPop = data.getCombatData().getLastTotemPopTime();
        if (lastPop <= 0) return;

        var offHand = p.getInventory().getItemInOffHand();
        if (offHand.getType() != org.bukkit.Material.TOTEM_OF_UNDYING) return;

        long now  = System.currentTimeMillis();
        long diff = now - lastPop;
        if (diff <= 0 || diff > MAX_SWAP_TIME_MS) return;

        swapTimes.addLast(diff);
        if (swapTimes.size() > 20) swapTimes.removeFirst();
        if (swapTimes.size() < MIN_SAMPLES) return;

        double mean = swapTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        double variance = swapTimes.stream()
                .mapToDouble(t -> (t - mean) * (t - mean))
                .average().orElse(0);
        double stddev = Math.sqrt(variance);

        if (stddev < MAX_STDDEV_MS) {
            if (!canBuffer()) fail(data,
                    String.format("swapStddev=%.2fms mean=%.1fms samples=%d", stddev, mean, swapTimes.size()));
        }
    }
}
