package me.dieuanh.atc.check.combat;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.data.PlayerData;

public abstract class CombatCheck extends Check {
    protected CombatCheck(DieuAnhATC plugin) {
        super(plugin);
    }

    public abstract void handle(PlayerData data, PacketReceiveEvent event);
}
