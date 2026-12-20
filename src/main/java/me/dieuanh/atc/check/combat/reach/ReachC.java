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

@CheckInfo(
        name = "Reach",
        type = "C",
        category = CheckCategory.COMBAT,
        description = "Attack timing consistency"
)
public class ReachC extends CombatCheck {

    private static final int BUFFER_THRESHOLD = 4;

    private long lastAttackTime = 0;
    private double lastDistance = -1.0;
    private int consecutiveIncreasingAttacks = 0;
    private int buffer = 0;

    public ReachC(DieuAnhATC plugin) {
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

        long now = System.currentTimeMillis();
        Location playerLoc = player.getLocation();
        Location targetLoc = target.getLocation();
        double distance = playerLoc.distance(targetLoc);

        int ping = data.getPing();
        double pingFactor = 1.0 + (ping / 200.0);

        if (lastDistance >= 0 && lastAttackTime > 0) {
            long timeDelta = now - lastAttackTime;
            double compensatedWindow = 500 * pingFactor;

            if (timeDelta < compensatedWindow && distance > lastDistance + 0.5) {
                consecutiveIncreasingAttacks++;

                if (consecutiveIncreasingAttacks >= 3) {
                    buffer++;
                    if (buffer >= BUFFER_THRESHOLD) {
                        fail(data, String.format("dist=%.2f lastDist=%.2f delta=%dms streak=%d",
                                distance, lastDistance, timeDelta, consecutiveIncreasingAttacks));
                        buffer = 0;
                        consecutiveIncreasingAttacks = 0;
                    }
                }
            } else {
                consecutiveIncreasingAttacks = Math.max(0, consecutiveIncreasingAttacks - 1);
                buffer = Math.max(0, buffer - 1);
            }
        }

        lastAttackTime = now;
        lastDistance = distance;
    }
}
