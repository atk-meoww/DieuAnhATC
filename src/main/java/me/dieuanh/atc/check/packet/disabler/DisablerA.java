package me.dieuanh.atc.check.packet.disabler;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * Disabler A — Transaction / Keep-Alive flooding.
 *
 * Một số disabler hack gửi hàng loạt Window Confirm (transaction) sai
 * sequence để khiến anticheat mất track trạng thái. Dấu hiệu:
 *   - Nhiều hơn THRESHOLD window-confirm trong 1 giây
 *   - Hoặc: không có bất kỳ keep-alive reply nào sau TIMEOUT ms
 *
 * Logic per-player, mỗi instance check độc lập.
 */
@CheckInfo(name = "Disabler", type = "A", category = CheckCategory.PACKET,
        description = "Transaction / Keep-Alive exploit")
public class DisablerA extends PacketCheck {

    private static final int  CONFIRM_FLOOD_THRESHOLD = 20;
    private int  confirmCount  = 0;
    private long confirmWindow = 0L;

    private static final long KEEPALIVE_TIMEOUT_MS = 30_000L;
    private long lastKeepAliveOut = 0L;
    private long lastKeepAliveIn  = 0L;

    public DisablerA(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        var type = event.getPacketType();

        if (type == PacketType.Play.Client.WINDOW_CONFIRMATION) {
            long now = System.currentTimeMillis();
            if (now - confirmWindow > 1000L) {
                confirmCount  = 0;
                confirmWindow = now;
            }
            confirmCount++;
            if (confirmCount > CONFIRM_FLOOD_THRESHOLD) {
                if (!canBuffer()) fail(data,
                        String.format("confirmFlood=%d/s", confirmCount));
            }
            return;
        }

        if (type == PacketType.Play.Client.KEEP_ALIVE) {
            lastKeepAliveIn = System.currentTimeMillis();
            return;
        }

        if (type == PacketType.Play.Client.PLAYER_POSITION
                || type == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION) {

            long now = System.currentTimeMillis();
            if (lastKeepAliveOut == 0L) { lastKeepAliveOut = now; return; }
            if (lastKeepAliveIn  == 0L) { lastKeepAliveIn  = now; return; }

            long lag = lastKeepAliveIn - lastKeepAliveOut;
            if (lag > KEEPALIVE_TIMEOUT_MS) {
                if (!canBuffer()) fail(data,
                        String.format("keepAliveDelay=%dms", lag));
                lastKeepAliveOut = now;
            }
        }
    }
}
