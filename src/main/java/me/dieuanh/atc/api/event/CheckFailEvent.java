package me.dieuanh.atc.api.event;

import me.dieuanh.atc.api.check.Check;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a check detects a violation.
 * Cancel this event to suppress the violation (alert, VL increment, punishment).
 */
public class CheckFailEvent extends Event implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player player;
    private final Check check;
    private final double vl;
    private final String debug;
    private boolean cancelled;

    public CheckFailEvent(@NotNull Player player, @NotNull Check check, double vl, @NotNull String debug) {
        super(false);
        this.player = player;
        this.check = check;
        this.vl = vl;
        this.debug = debug;
        this.cancelled = false;
    }

    public @NotNull Player getPlayer() {
        return player;
    }

    public @NotNull Check getCheck() {
        return check;
    }

    public double getVl() {
        return vl;
    }

    public @NotNull String getDebug() {
        return debug;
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
