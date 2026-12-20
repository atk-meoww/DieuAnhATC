package me.dieuanh.atc.api.event;

import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.api.punishment.PunishmentType;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Fired before a player is punished by the anticheat.
 * Cancel this event to prevent the punishment from executing.
 */
public class PlayerPunishEvent extends Event implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player player;
    private final Check check;
    private final PunishmentType type;
    private final String caseId;
    private boolean cancelled;

    public PlayerPunishEvent(@NotNull Player player, @NotNull Check check,
                             @NotNull PunishmentType type, @NotNull String caseId) {
        super(false);
        this.player = player;
        this.check = check;
        this.type = type;
        this.caseId = caseId;
        this.cancelled = false;
    }

    public @NotNull Player getPlayer() {
        return player;
    }

    public @NotNull Check getCheck() {
        return check;
    }

    public @NotNull PunishmentType getType() {
        return type;
    }

    public @NotNull String getCaseId() {
        return caseId;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
