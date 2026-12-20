package me.dieuanh.atc.check.combat.autoclicker;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.combat.CombatCheck;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.data.processor.ClickData;

@CheckInfo(
        name = "AutoClicker",
        type = "A",
        category = CheckCategory.COMBAT,
        description = "CPS consistency"
)
public class AutoClickerA extends CombatCheck {

    private static final double MAX_CPS = 20.0;

    public AutoClickerA(DieuAnhATC plugin) {
        super(plugin);
    }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.ANIMATION) return;

        ClickData clickData = data.getClickData();
        if (clickData == null) return;

        double cps = clickData.getCps();

        if (cps > MAX_CPS) {
            fail(data, String.format("cps=%.1f", cps));
        }
    }
}
