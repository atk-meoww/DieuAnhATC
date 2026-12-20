package me.dieuanh.atc.check.combat.autoclicker;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.data.processor.ClickData;

import java.util.List;

@CheckInfo(
        name = "AutoClicker",
        type = "D",
        category = CheckCategory.COMBAT,
        description = "Double-click detection"
)
public class AutoClickerD extends CombatCheck {

    private static final long DOUBLE_CLICK_THRESHOLD = 20L;
    private static final int MAX_DOUBLES_ALLOWED = 3;
    private static final int SAMPLE_WINDOW = 20;
    private static final int BUFFER_THRESHOLD = 2;

    private int buffer = 0;

    public AutoClickerD(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.ANIMATION) return;

        ClickData clickData = data.getClickData();
        if (clickData == null) return;

        List<Long> intervals = clickData.getClickIntervals();
        if (intervals == null || intervals.size() < SAMPLE_WINDOW) return;

        int doubleClicks = 0;
        int startIndex = Math.max(0, intervals.size() - SAMPLE_WINDOW);

        for (int i = startIndex; i < intervals.size(); i++) {
            if (intervals.get(i) < DOUBLE_CLICK_THRESHOLD) {
                doubleClicks++;
            }
        }

        if (doubleClicks > MAX_DOUBLES_ALLOWED) {
            buffer++;
            if (buffer >= BUFFER_THRESHOLD) {
                fail(data, String.format("doubles=%d", doubleClicks));
                buffer = 0;
            }
        } else {
            buffer = Math.max(0, buffer - 1);
        }
    }
}
