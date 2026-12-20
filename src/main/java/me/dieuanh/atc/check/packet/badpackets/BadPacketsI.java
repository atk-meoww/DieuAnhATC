package me.dieuanh.atc.check.packet.badpackets;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerAbilities;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.CheckCategory;
import me.dieuanh.atc.api.check.CheckInfo;
import me.dieuanh.atc.check.player.PacketCheck;
import me.dieuanh.atc.data.PlayerData;

/**
 * BadPackets I — Invalid player abilities flags.
 *
 * Client gửi PLAYER_ABILITIES để bật flying. Nếu player không được phép
 * bay (allowFlight = false) nhưng vẫn gửi flying=true → exploit.
 */
@CheckInfo(name = "BadPackets", type = "I", category = CheckCategory.PACKET,
        description = "Illegal abilities flags (fly without permission)")
public class BadPacketsI extends PacketCheck {

    public BadPacketsI(DieuAnhATC plugin) { super(plugin); }

    @Override
    public void handle(PlayerData data, PacketReceiveEvent event) {
        if (event.getPacketType() != PacketType.Play.Client.PLAYER_ABILITIES) return;
        try {
            var wrapper = new WrapperPlayClientPlayerAbilities(event);
            var player  = data.getPlayer();
            if (player == null) return;
            if (wrapper.isFlying() && !player.getAllowFlight() && !player.isFlying()) {
                fail(data, "flyAbilityExploit");
            }
        } catch (Exception ignored) {}
    }
}
