package me.dieuanh.atc.check.combat.reach;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.Location;

@CheckInfo(
        name = "Reach",
        type = "A",
        category = CheckCategory.COMBAT,
        description = "Distance-based reach detection"
)
public class ReachA extends CombatCheck {

    private static final double BASE_MAX_REACH = 3.0;
    private static final double PING_REACH_FACTOR = 0.3;
    private static final int BUFFER_THRESHOLD = 3;

    private int buffer = 0;

    public ReachA(DieuAnhATC plugin) {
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

        Location eyeLoc    = player.getEyeLocation();
        Location targetLoc = target.getLocation();
        double distance = eyeLoc.distance(targetLoc);

        int ping = data.getPing();
        double pingTolerance = (ping / 200.0) * PING_REACH_FACTOR;
        double compensatedReach = BASE_MAX_REACH + pingTolerance;

        if (distance > compensatedReach) {
            buffer++;
            if (buffer >= BUFFER_THRESHOLD) {
                fail(data, String.format("reach=%.2f max=%.2f", distance, compensatedReach));
                buffer = 0;
            }
        } else {
            buffer = Math.max(0, buffer - 1);
        }
    }
}
