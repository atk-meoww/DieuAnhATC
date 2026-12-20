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
        type = "A",
        category = CheckCategory.COMBAT,
        description = "Smoothing detection"
)
public class AimAssistA extends CombatCheck {

    private static final double BASE_SMOOTHNESS_THRESHOLD = 0.01;
    private static final double LOW_DPI_DELTA_THRESHOLD = 3.0;
    private static final int TOLERANCE_BUFFER_THRESHOLD = 8;
    private static final int BUFFER_THRESHOLD = 4;
    private static final int MIN_ROTATION_SAMPLES = 10;

    /**
     * Stores recent rotation delta magnitudes to analyze jerk (second derivative).
     * We track the magnitude of the combined yaw+pitch delta over time.
     */
    private final Deque<Double> rotationDeltas = new LinkedList<>();
    private final Deque<Double> rotationAccelerations = new LinkedList<>();

    private int buffer = 0;
    private int toleranceBuffer = 0;

    public AimAssistA(DieuAnhATC plugin) {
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
        double deltaMagnitude = Math.sqrt(deltaYaw * deltaYaw + deltaPitch * deltaPitch);

        if (deltaMagnitude < 0.01) return;

        rotationDeltas.addLast(deltaMagnitude);
        if (rotationDeltas.size() > 20) {
            rotationDeltas.pollFirst();
        }

        if (rotationDeltas.size() >= 2) {
            Double[] deltas = rotationDeltas.toArray(new Double[0]);
            double acceleration = deltas[deltas.length - 1] - deltas[deltas.length - 2];

            rotationAccelerations.addLast(acceleration);
            if (rotationAccelerations.size() > 20) {
                rotationAccelerations.pollFirst();
            }
        }

        if (rotationAccelerations.size() < MIN_ROTATION_SAMPLES) return;

        Double[] accels = rotationAccelerations.toArray(new Double[0]);
        double jerkSum = 0;
        int jerkCount = 0;

        for (int i = 1; i < accels.length; i++) {
            double jerk = Math.abs(accels[i] - accels[i - 1]);
            jerkSum += jerk;
            jerkCount++;
        }

        double avgJerk = jerkSum / jerkCount;

        int ping = data.getPing();
        double pingFactor = 1.0 + (ping / 200.0);

        double tps = plugin.getTpsUtil().getTps();
        double tpsFactor = 20.0 / Math.max(1, tps);

        double compensatedThreshold = BASE_SMOOTHNESS_THRESHOLD * pingFactor * tpsFactor;

        if (avgJerk < compensatedThreshold && deltaMagnitude > 0.5) {
            if (deltaMagnitude < LOW_DPI_DELTA_THRESHOLD) {
                toleranceBuffer++;
                if (toleranceBuffer >= TOLERANCE_BUFFER_THRESHOLD) {
                    fail(data, String.format("smoothness=%.3f deltaYaw=%.1f (low-dpi tolerated x%d)",
                            avgJerk, deltaYaw, toleranceBuffer));
                    toleranceBuffer = 0;
                }
                return;
            }

            buffer++;
            if (buffer >= BUFFER_THRESHOLD) {
                fail(data, String.format("smoothness=%.3f deltaYaw=%.1f", avgJerk, deltaYaw));
                buffer = 0;
            }
        } else {
            buffer = Math.max(0, buffer - 1);
            toleranceBuffer = Math.max(0, toleranceBuffer - 1);
        }
    }
}
