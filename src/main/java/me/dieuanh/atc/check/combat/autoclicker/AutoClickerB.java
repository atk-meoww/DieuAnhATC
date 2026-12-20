package me.dieuanh.atc.check.combat.autoclicker;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.data.processor.ClickData;

import java.util.List;

@CheckInfo(
        name = "AutoClicker",
        type = "B",
        category = CheckCategory.COMBAT,
        description = "Statistical click analysis"
)
public class AutoClickerB extends CombatCheck {

    private static final double MAX_STDDEV_THRESHOLD = 10.0;
    private static final double MIN_CPS_THRESHOLD = 12.0;
    private static final int MIN_SAMPLES = 10;
    private static final int BUFFER_THRESHOLD = 3;

    private int buffer = 0;

    public AutoClickerB(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.ANIMATION) return;

        ClickData clickData = data.getClickData();
        if (clickData == null) return;

        double cps = clickData.getCps();
        List<Long> intervals = clickData.getClickIntervals();

        if (intervals == null || intervals.size() < MIN_SAMPLES) return;
        if (cps < MIN_CPS_THRESHOLD) return;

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

        if (stddev < MAX_STDDEV_THRESHOLD) {
            buffer++;
            if (buffer >= BUFFER_THRESHOLD) {
                fail(data, String.format("stddev=%.1f cps=%.1f", stddev, cps));
                buffer = 0;
            }
        } else {
            buffer = Math.max(0, buffer - 1);
        }
    }
}
