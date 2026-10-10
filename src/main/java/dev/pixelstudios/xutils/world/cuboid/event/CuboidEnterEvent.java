package dev.pixelstudios.xutils.world.cuboid.event;

import dev.pixelstudios.xutils.world.cuboid.Cuboid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** Cancellable event fired when a player enters a cuboid. */
@Getter
@RequiredArgsConstructor
public class CuboidEnterEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final Cuboid cuboid;

    @Setter
    private boolean cancelled;

    /** Returns the handler list shared by this event type. */
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    /** Returns the handler list shared by this event type. */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

}
