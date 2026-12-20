package me.dieuanh.atc.network;

import com.github.retrooper.packetevents.event.*;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.*;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class PacketProcessor extends PacketListenerAbstract {
    private final DieuAnhATC plugin;

    public PacketProcessor(DieuAnhATC plugin) {
        super(PacketListenerPriority.NORMAL);
        this.plugin = plugin;
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        PlayerData data = plugin.getPlayerDataManager().get(player.getUniqueId());
        if (data == null) return;

        var type = event.getPacketType();

        if (type == PacketType.Play.Client.PLAYER_POSITION ||
            type == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION) {
            handleMovement(event, data, type);
        }
        else if (type == PacketType.Play.Client.PLAYER_ROTATION) {
            handleRotation(event, data);
        }
        else if (type == PacketType.Play.Client.INTERACT_ENTITY) {
            handleAttack(event, data);
        }
        else if (type == PacketType.Play.Client.ANIMATION) {
            data.getClickData().addClick(System.currentTimeMillis());
        }
        else if (type == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            data.getMovementData().setLastBlockPlaceTime(System.currentTimeMillis());
            runWorldChecks(data, event);
        }
        else if (type == PacketType.Play.Client.PLAYER_DIGGING) {
            runWorldChecks(data, event);
        }
        else if (type == PacketType.Play.Client.CLOSE_WINDOW) {
            data.getMovementData().setInventoryOpen(false);
        }
        else if (type == PacketType.Play.Client.CLICK_WINDOW) {
            data.getMovementData().setInventoryOpen(true);
        }
        else if (type == PacketType.Play.Client.PLAYER_FLYING) {
            data.getMovementData().recordPacket();
        }

        runPacketChecks(data, event);

        data.incrementSamples();
    }

    private void handleMovement(PacketReceiveEvent event, PlayerData data, Object type) {
        double x, y, z;
        float yaw, pitch;
        boolean onGround;

        if (type == PacketType.Play.Client.PLAYER_POSITION) {
            var packet = new WrapperPlayClientPlayerPosition(event);
            x = packet.getLocation().getX();
            y = packet.getLocation().getY();
            z = packet.getLocation().getZ();
            yaw = data.getMovementData().getYaw();
            pitch = data.getMovementData().getPitch();
            onGround = packet.isOnGround();
        } else {
            var packet = new WrapperPlayClientPlayerPositionAndRotation(event);
            x = packet.getLocation().getX();
            y = packet.getLocation().getY();
            z = packet.getLocation().getZ();
            yaw = packet.getLocation().getYaw();
            pitch = packet.getLocation().getPitch();
            onGround = packet.isOnGround();
        }

        data.getMovementData().update(x, y, z, yaw, pitch, onGround);
        data.getMovementData().recordPacket();

        for (Check check : data.getChecks()) {
            if (check.isEnabled() && check.getCategory() == CheckCategory.MOVEMENT) {
                if (check instanceof MovementCheck mc) mc.handle(data, event);
            }
        }

        for (Check check : data.getChecks()) {
            if (check.isEnabled() && check.getCategory() == CheckCategory.PLAYER) {
                if (check instanceof PacketCheck pc) pc.handle(data, event);
            }
        }
    }

    private void handleRotation(PacketReceiveEvent event, PlayerData data) {
        var packet = new WrapperPlayClientPlayerRotation(event);
        float newYaw   = packet.getYaw();
        float newPitch = packet.getPitch();
        float oldYaw   = data.getMovementData().getYaw();
        float oldPitch = data.getMovementData().getPitch();
        data.getMovementData().updateRotation(newYaw, newPitch);
        data.getRotationData().update(newYaw - oldYaw, newPitch - oldPitch);
    }

    private void handleAttack(PacketReceiveEvent event, PlayerData data) {
        var packet = new WrapperPlayClientInteractEntity(event);
        if (packet.getAction() != WrapperPlayClientInteractEntity.InteractAction.ATTACK) return;

        int entityId = packet.getEntityId();
        Player player = data.getPlayer();
        if (player == null) return;

        Entity target = null;
        for (Entity e : player.getWorld().getNearbyEntities(player.getLocation(), 10, 10, 10)) {
            if (e.getEntityId() == entityId) { target = e; break; }
        }
        if (target == null) return;

        data.getCombatData().recordAttack(target, player.getLocation().getYaw(), player.getLocation().getPitch());

        for (Check check : data.getChecks()) {
            if (check.isEnabled() && check.getCategory() == CheckCategory.COMBAT) {
                if (check instanceof CombatCheck cc) cc.handle(data, event);
            }
        }
    }

    private void runWorldChecks(PlayerData data, PacketReceiveEvent event) {
        for (Check check : data.getChecks()) {
            if (check.isEnabled() && check.getCategory() == CheckCategory.WORLD) {
                if (check instanceof PacketCheck pc) pc.handle(data, event);
            }
        }
    }

    private void runPacketChecks(PlayerData data, PacketReceiveEvent event) {
        for (Check check : data.getChecks()) {
            if (check.isEnabled() && check.getCategory() == CheckCategory.PACKET) {
                if (check instanceof PacketCheck pc) pc.handle(data, event);
            }
        }
    }
}
