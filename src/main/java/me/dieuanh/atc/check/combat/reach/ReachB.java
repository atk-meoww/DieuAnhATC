package me.dieuanh.atc.check.combat.reach;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

@CheckInfo(
        name = "Reach",
        type = "B",
        category = CheckCategory.COMBAT,
        description = "Hitbox expansion detection"
)
public class ReachB extends CombatCheck {

    private static final double MAX_ATTACK_ANGLE = 80.0;
    private static final int BUFFER_THRESHOLD = 3;

    private int buffer = 0;

    public ReachB(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.INTERACT_ENTITY) return;

        WrapperPlayClientInteractEntity wrapper = new WrapperPlayClientInteractEntity(event);
        if (wrapper.getAction() != WrapperPlayClientInteractEntity.InteractAction.ATTACK) return;

        Player player = data.getPlayer();
        if (player == null) return;

        int entityId = wrapper.getEntityId();
        Entity target = null;

        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), 10, 10, 10)) {
            if (entity.getEntityId() == entityId) {
                target = entity;
                break;
            }
        }

        if (target == null) return;

        Location eyeLocation = player.getEyeLocation();
        Vector lookDirection = eyeLocation.getDirection().normalize();

        Location targetCenter = target.getLocation().add(0, target.getHeight() / 2.0, 0);
        Vector toTarget = targetCenter.toVector().subtract(eyeLocation.toVector()).normalize();

        double dotProduct = lookDirection.dot(toTarget);
        dotProduct = Math.max(-1.0, Math.min(1.0, dotProduct));
        double angle = Math.toDegrees(Math.acos(dotProduct));

        int ping = data.getPing();
        double pingTolerance = (ping / 200.0) * 10.0;
        double compensatedAngle = MAX_ATTACK_ANGLE + pingTolerance;

        if (angle > compensatedAngle) {
            buffer++;
            if (buffer >= BUFFER_THRESHOLD) {
                fail(data, String.format("angle=%.1f max=%.1f", angle, compensatedAngle));
                buffer = 0;
            }
        } else {
            buffer = Math.max(0, buffer - 1);
        }
    }
}
