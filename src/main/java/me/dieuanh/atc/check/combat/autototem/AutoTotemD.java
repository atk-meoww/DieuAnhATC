package me.dieuanh.atc.check.combat.autototem;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientHeldItemChange;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * AutoTotem D — Hotbar slot change during totem pop window.
 *
 * AutoTotem macro thường phải chuyển totem sang offhand từ một slot hotbar.
 * Nếu player đổi slot hotbar trong vòng < 60ms sau khi totem pop,
 * và ngay sau đó offhand có totem → nhiều khả năng là macro.
 *
 * Con người thực tế không thể phản xạ đổi slot trong < 60ms.
 */
@CheckInfo(name = "AutoTotem", type = "D", category = CheckCategory.COMBAT,
        description = "Slot change after pop")
public class AutoTotemD extends CombatCheck {

    private static final long REACTION_THRESHOLD_MS = 60L;

    private long lastSlotChangeTime = 0L;
    private int  lastSlot          = -1;

    public AutoTotemD(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.HELD_ITEM_CHANGE) {
            var wrapper = new WrapperPlayClientHeldItemChange(event);
            int newSlot = wrapper.getSlot();
            if (lastSlot != -1 && newSlot != lastSlot) {
                lastSlotChangeTime = System.currentTimeMillis();
            }
            lastSlot = newSlot;
            return;
        }

        var p = data.getPlayer();
        if (p == null) return;

        long lastPop = data.getCombatData().getLastTotemPopTime();
        if (lastPop <= 0 || lastSlotChangeTime <= 0) return;

        long timeSincePop        = System.currentTimeMillis() - lastPop;
        long timeSinceSlotChange = System.currentTimeMillis() - lastSlotChangeTime;

        if (timeSincePop < 200 && timeSinceSlotChange < REACTION_THRESHOLD_MS) {
            var offHand = p.getInventory().getItemInOffHand();
            if (offHand.getType() == org.bukkit.Material.TOTEM_OF_UNDYING) {
                if (!canBuffer()) fail(data,
                        String.format("slotSwap=%dms afterPop=%dms", timeSinceSlotChange, timeSincePop));
            }
        }
    }
}
