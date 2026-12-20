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
        type = "C",
        category = CheckCategory.COMBAT,
        description = "Kurtosis analysis"
)
public class AutoClickerC extends CombatCheck {

    private static final double KURTOSIS_THRESHOLD = 10.0;
    private static final int MIN_SAMPLES = 15;
    private static final int BUFFER_THRESHOLD = 3;

    private int buffer = 0;

    public AutoClickerC(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.ANIMATION) return;

        ClickData clickData = data.getClickData();
        if (clickData == null) return;

        List<Long> intervals = clickData.getClickIntervals();
        if (intervals == null || intervals.size() < MIN_SAMPLES) return;

        double kurtosis = calculateKurtosis(intervals);

        if (kurtosis > KURTOSIS_THRESHOLD) {
            buffer++;
            if (buffer >= BUFFER_THRESHOLD) {
                fail(data, String.format("kurtosis=%.2f", kurtosis));
                buffer = 0;
            }
        } else {
            buffer = Math.max(0, buffer - 1);
        }
    }

    /**
     * Calculates the excess kurtosis of a list of interval values.
     * High kurtosis indicates a very sharp distribution peak (leptokurtic),
     * which is characteristic of autoclickers producing near-identical intervals.
     *
     * Formula: kurtosis = (n * Σ(xi - mean)^4) / (Σ(xi - mean)^2)^2 - 3
     *
     * @param intervals the list of click intervals
     * @return the excess kurtosis value
     */
    private double calculateKurtosis(List<Long> intervals) {
        int n = intervals.size();
        if (n < 4) return 0.0;

        double sum = 0;
        for (long interval : intervals) {
            sum += interval;
        }
        double mean = sum / n;

        double m2 = 0;
        double m4 = 0;

        for (long interval : intervals) {
            double diff = interval - mean;
            double diffSq = diff * diff;
            m2 += diffSq;
            m4 += diffSq * diffSq;
        }

        m2 /= n;
        m4 /= n;

        if (m2 == 0) return 0.0;

        return (m4 / (m2 * m2)) - 3.0;
    }
}
