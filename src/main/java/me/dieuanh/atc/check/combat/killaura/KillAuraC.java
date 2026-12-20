package me.dieuanh.atc.check.combat.killaura;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.data.processor.RotationData;

import java.util.LinkedList;
import java.util.Deque;

@CheckInfo(
        name = "KillAura",
        type = "C",
        category = CheckCategory.COMBAT,
        description = "Multi-target switch speed"
)
public class KillAuraC extends CombatCheck {

    private static final long BASE_TIME_WINDOW = 500L;
    private static final int BASE_TARGET_THRESHOLD = 3;
    private static final double LOW_DPI_DELTA_THRESHOLD = 5.0;
    private static final int TOLERANCE_BUFFER_THRESHOLD = 5;

    private final Deque<TargetEntry> recentTargets = new LinkedList<>();
    private int buffer = 0;
    private int toleranceBuffer = 0;

    public KillAuraC(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.INTERACT_ENTITY) return;

        WrapperPlayClientInteractEntity wrapper = new WrapperPlayClientInteractEntity(event);
        if (wrapper.getAction() != WrapperPlayClientInteractEntity.InteractAction.ATTACK) return;

        int entityId = wrapper.getEntityId();
        long now = System.currentTimeMillis();

        int ping = data.getPing();
        double pingFactor = 1.0 + (ping / 200.0);

        double tps = plugin.getTpsUtil().getTps();
        double tpsFactor = 20.0 / Math.max(1, tps);

        long compensatedWindow = (long) (BASE_TIME_WINDOW * pingFactor * tpsFactor);

        RotationData rotationData = data.getRotationData();
        float rotationDelta = 0;
        if (rotationData != null) {
            rotationDelta = Math.abs(rotationData.getDeltaYaw()) + Math.abs(rotationData.getDeltaPitch());
        }

        recentTargets.addLast(new TargetEntry(entityId, now));

        while (!recentTargets.isEmpty() && (now - recentTargets.peekFirst().timestamp) > compensatedWindow) {
            recentTargets.pollFirst();
        }

        long uniqueTargets = recentTargets.stream()
                .mapToInt(e -> e.entityId)
                .distinct()
                .count();

        if (uniqueTargets >= BASE_TARGET_THRESHOLD) {
            if (rotationDelta < LOW_DPI_DELTA_THRESHOLD) {
                toleranceBuffer++;
                if (toleranceBuffer >= TOLERANCE_BUFFER_THRESHOLD) {
                    fail(data, String.format("targets=%d window=%dms (low-dpi tolerated x%d)",
                            uniqueTargets, compensatedWindow, toleranceBuffer));
                    toleranceBuffer = 0;
                }
                return;
            }

            buffer++;
            if (buffer >= 2) {
                fail(data, String.format("targets=%d window=%dms", uniqueTargets, compensatedWindow));
                buffer = 0;
                recentTargets.clear();
            }
        } else {
            buffer = Math.max(0, buffer - 1);
            toleranceBuffer = Math.max(0, toleranceBuffer - 1);
        }
    }

    private record TargetEntry(int entityId, long timestamp) {
    }
}
