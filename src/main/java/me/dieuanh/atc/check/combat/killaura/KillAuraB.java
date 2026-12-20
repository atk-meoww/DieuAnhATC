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

@CheckInfo(
        name = "KillAura",
        type = "B",
        category = CheckCategory.COMBAT,
        description = "Snap rotation detection"
)
public class KillAuraB extends CombatCheck {

    private static final double BASE_SNAP_THRESHOLD = 60.0;
    private static final int BUFFER_THRESHOLD = 3;

    private int buffer = 0;
    private long lastAttackTime = 0;

    public KillAuraB(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.INTERACT_ENTITY) return;

        WrapperPlayClientInteractEntity wrapper = new WrapperPlayClientInteractEntity(event);
        if (wrapper.getAction() != WrapperPlayClientInteractEntity.InteractAction.ATTACK) return;

        long now = System.currentTimeMillis();

        RotationData rotationData = data.getRotationData();
        if (rotationData == null) return;

        float deltaYaw = Math.abs(rotationData.getDeltaYaw());

        int ping = data.getPing();
        double pingFactor = 1.0 + (ping / 200.0);

        double tps = plugin.getTpsUtil().getTps();
        double tpsFactor = 20.0 / Math.max(1, tps);

        double compensatedThreshold = BASE_SNAP_THRESHOLD * pingFactor * tpsFactor;

        boolean isRapidAttack = lastAttackTime > 0 && (now - lastAttackTime) < 200 * pingFactor;

        if (deltaYaw > compensatedThreshold && isRapidAttack) {
            buffer++;
            if (buffer >= BUFFER_THRESHOLD) {
                fail(data, String.format("deltaYaw=%.1f", deltaYaw));
                buffer = 0;
            }
        } else {
            buffer = Math.max(0, buffer - 1);
        }

        lastAttackTime = now;
    }
}
