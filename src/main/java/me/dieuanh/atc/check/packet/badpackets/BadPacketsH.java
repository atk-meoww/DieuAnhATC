package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * BadPackets H — Tab-complete spam.
 *
 * Gửi quá nhiều packet TAB_COMPLETE trong 1 giây là dấu hiệu của
 * lag-machine exploit (tab spam với chuỗi dài để làm lag server).
 */
@CheckInfo(name = "BadPackets", type = "H", category = CheckCategory.PACKET,
        description = "Tab-complete spam")
public class BadPacketsH extends PacketCheck {

    private static final int MAX_TAB_PER_SECOND = 10;

    private int tabCount = 0;
    private long windowStart = 0L;

    public BadPacketsH(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.TAB_COMPLETE) return;
        long now = System.currentTimeMillis();
        if (now - windowStart > 1000L) {
            tabCount = 0;
            windowStart = now;
        }
        tabCount++;
        if (tabCount > MAX_TAB_PER_SECOND) {
            if (!canBuffer()) fail(data, String.format("tabSpam=%d/s", tabCount));
        }
    }
}
