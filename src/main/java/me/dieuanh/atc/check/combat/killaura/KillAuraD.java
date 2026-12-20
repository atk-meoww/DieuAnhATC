package me.dieuanh.atc.check.combat.killaura;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.data.processor.CombatData;

import java.util.List;

@CheckInfo(
        name = "KillAura",
        type = "D",
        category = CheckCategory.COMBAT,
        description = "Attack timing consistency"
)
public class KillAuraD extends CombatCheck {

    private static final double BASE_STDDEV_THRESHOLD = 15.0;
    private static final int MIN_SAMPLES = 8;
    private static final int CONSECUTIVE_THRESHOLD = 5;
    private static final int TOLERANCE_BUFFER_THRESHOLD = 5;

    private int consecutiveLowStddev = 0;
    private int toleranceBuffer = 0;
    private int buffer = 0;

    public KillAuraD(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.INTERACT_ENTITY) return;

        WrapperPlayClientInteractEntity wrapper = new WrapperPlayClientInteractEntity(event);
        if (wrapper.getAction() != WrapperPlayClientInteractEntity.InteractAction.ATTACK) return;

        CombatData combatData = data.getCombatData();
        if (combatData == null) return;

        List<Long> intervals = combatData.getAttackIntervals();
        if (intervals == null || intervals.size() < MIN_SAMPLES) return;

        double sum = 0;
        for (long interval : intervals) {
            sum += interval;
        }
        double avg = sum / intervals.size();

        double varianceSum = 0;
        for (long interval : intervals) {
            double diff = interval - avg;
            varianceSum += diff * diff;
        }
        double stddev = Math.sqrt(varianceSum / intervals.size());

        int ping = data.getPing();
        double pingFactor = 1.0 + (ping / 200.0);

        double tps = plugin.getTpsUtil().getTps();
        double tpsFactor = 20.0 / Math.max(1, tps);

        double compensatedThreshold = BASE_STDDEV_THRESHOLD * pingFactor * tpsFactor;

        if (stddev < compensatedThreshold) {
            consecutiveLowStddev++;

            if (consecutiveLowStddev < CONSECUTIVE_THRESHOLD) {
                toleranceBuffer++;
                if (toleranceBuffer >= TOLERANCE_BUFFER_THRESHOLD) {
                    fail(data, String.format("stddev=%.1f avg=%.1f (tolerance exceeded)", stddev, avg));
                    toleranceBuffer = 0;
                    consecutiveLowStddev = 0;
                }
                return;
            }

            buffer++;
            if (buffer >= 2) {
                fail(data, String.format("stddev=%.1f avg=%.1f", stddev, avg));
                buffer = 0;
                consecutiveLowStddev = 0;
            }
        } else {
            consecutiveLowStddev = Math.max(0, consecutiveLowStddev - 1);
            buffer = Math.max(0, buffer - 1);
            toleranceBuffer = Math.max(0, toleranceBuffer - 1);
        }
    }
}
