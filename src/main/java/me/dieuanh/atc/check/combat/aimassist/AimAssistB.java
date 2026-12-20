package me.dieuanh.atc.check.combat.aimassist;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.data.processor.RotationData;

import java.util.LinkedList;
import java.util.Deque;

@CheckInfo(
        name = "AimAssist",
        type = "B",
        category = CheckCategory.COMBAT,
        description = "GCD analysis"
)
public class AimAssistB extends CombatCheck {

    private static final int MIN_SAMPLES = 10;
    private static final int MAX_SAMPLES = 40;
    private static final int BUFFER_THRESHOLD = 3;
    private static final int TOLERANCE_BUFFER_THRESHOLD = 5;

    /**
     * Stores recent yaw and pitch deltas (as expanded values) for GCD computation.
     */
    private final Deque<Long> expandedYawDeltas = new LinkedList<>();
    private final Deque<Long> expandedPitchDeltas = new LinkedList<>();

    private int buffer = 0;
    private int toleranceBuffer = 0;
    private int consecutiveAnomalies = 0;

    public AimAssistB(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.PLAYER_ROTATION
                && event.getPacketType() != PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION) {
            return;
        }

        RotationData rotationData = data.getRotationData();
        if (rotationData == null) return;

        float deltaYaw = Math.abs(rotationData.getDeltaYaw());
        float deltaPitch = Math.abs(rotationData.getDeltaPitch());

        if (deltaYaw < 0.001f && deltaPitch < 0.001f) return;

        long expandedYaw = Math.round(deltaYaw * 1_000_000.0);
        long expandedPitch = Math.round(deltaPitch * 1_000_000.0);

        if (expandedYaw > 0) {
            expandedYawDeltas.addLast(expandedYaw);
            if (expandedYawDeltas.size() > MAX_SAMPLES) expandedYawDeltas.pollFirst();
        }

        if (expandedPitch > 0) {
            expandedPitchDeltas.addLast(expandedPitch);
            if (expandedPitchDeltas.size() > MAX_SAMPLES) expandedPitchDeltas.pollFirst();
        }

        if (expandedYawDeltas.size() < MIN_SAMPLES) return;

        double yawGcd = computeGcd(expandedYawDeltas);
        double pitchGcd = computeGcd(expandedPitchDeltas);

        double yawGcdDegrees = yawGcd / 1_000_000.0;
        double pitchGcdDegrees = pitchGcd / 1_000_000.0;

        int ping = data.getPing();
        double pingFactor = 1.0 + (ping / 200.0);

        double tps = plugin.getTpsUtil().getTps();
        double tpsFactor = 20.0 / Math.max(1, tps);

        boolean yawAnomaly = yawGcdDegrees < 0.00001 && expandedYawDeltas.size() >= MIN_SAMPLES;
        boolean pitchAnomaly = pitchGcdDegrees < 0.00001 && expandedPitchDeltas.size() >= MIN_SAMPLES;

        boolean isPreciseGcd = isPerfectlyPrecise(yawGcdDegrees) || isPerfectlyPrecise(pitchGcdDegrees);

        if (yawAnomaly || pitchAnomaly || isPreciseGcd) {
            consecutiveAnomalies++;

            if (consecutiveAnomalies < TOLERANCE_BUFFER_THRESHOLD) {
                toleranceBuffer++;
                if (toleranceBuffer >= TOLERANCE_BUFFER_THRESHOLD) {
                    fail(data, String.format("gcd=%.6f (tolerance exceeded, anomalies=%d)",
                            yawGcdDegrees, consecutiveAnomalies));
                    toleranceBuffer = 0;
                    consecutiveAnomalies = 0;
                }
                return;
            }

            buffer++;
            if (buffer >= BUFFER_THRESHOLD) {
                fail(data, String.format("gcd=%.6f", yawGcdDegrees));
                buffer = 0;
                consecutiveAnomalies = 0;
            }
        } else {
            consecutiveAnomalies = Math.max(0, consecutiveAnomalies - 1);
            buffer = Math.max(0, buffer - 1);
            toleranceBuffer = Math.max(0, toleranceBuffer - 1);
        }
    }

    /**
     * Computes the GCD of all values in the deque using Euclidean algorithm.
     */
    private long computeGcd(Deque<Long> values) {
        long result = 0;
        for (long value : values) {
            result = gcd(result, value);
        }
        return result;
    }

    /**
     * Euclidean GCD algorithm.
     */
    private long gcd(long a, long b) {
        if (a == 0) return b;
        if (b == 0) return a;

        int iterations = 0;
        while (b != 0 && iterations < 100) {
            long temp = b;
            b = a % b;
            a = temp;
            iterations++;
        }
        return a;
    }

    /**
     * Checks if a GCD value is suspiciously precise — indicating computed/synthetic input.
     * Normal Minecraft sensitivity produces irrational-looking GCD values.
     * Synthetic input often produces round or highly precise values.
     */
    private boolean isPerfectlyPrecise(double gcdDegrees) {
        if (gcdDegrees <= 0) return false;

        double remainder = gcdDegrees % 0.01;
        return remainder < 0.000001 || (0.01 - remainder) < 0.000001;
    }
}
