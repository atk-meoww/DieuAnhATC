package me.dieuanh.atc.check.movement.jesus;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.*;
import me.dieuanh.atc.check.movement.MovementCheck;
import me.dieuanh.atc.data.PlayerData;
import org.bukkit.Material;
import org.bukkit.block.Block;
@CheckInfo(name = "Jesus", type = "A", category = CheckCategory.MOVEMENT, description = "Walking on liquids")
public class JesusA extends MovementCheck {
    public JesusA(DieuAnhATC plugin) { super(plugin); }
    @Override public void handle(PlayerData data, PacketReceiveEvent event) {
        var p = data.getPlayer();
        if (p == null || p.isFlying() || p.isInsideVehicle() || p.isGliding()) return;
        var md = data.getMovementData();
        Block below = p.getWorld().getBlockAt((int)Math.floor(md.getX()), (int)Math.floor(md.getY()-0.1), (int)Math.floor(md.getZ()));
        if (below.isLiquid() && md.isOnGround() && Math.abs(md.getDeltaY()) < 0.05) {
            if (!canBuffer()) fail(data, "walking on liquid");
        }
    }
}
