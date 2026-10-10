package dev.pixelstudios.xutils;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;

import java.util.function.Consumer;

/**
 * Utilities for registering, dispatching, and subscribing to Bukkit events.
 *
 * @param <T> event type handled by an instance of this class
 */
@RequiredArgsConstructor
public final class Events<T extends Event> implements EventExecutor, Listener {

    private final Class<T> eventClass;
    private final Consumer<T> handler;

    /** Registers a handler for an event at normal priority. */
    public static <T extends Event> void subscribe(Class<T> eventClass, Consumer<T> handler) {
        subscribe(eventClass, handler, EventPriority.NORMAL, false);
    }

    /** Registers a handler for an event at the given priority. */
    public static <T extends Event> void subscribe(Class<T> eventClass, Consumer<T> handler, EventPriority priority) {
        subscribe(eventClass, handler, priority, false);
    }

    /** Registers a handler and optionally skips events that have already been cancelled. */
    public static <T extends Event> void subscribe(Class<T> eventClass, Consumer<T> handler, boolean ignoreCancelled) {
        subscribe(eventClass, handler, EventPriority.NORMAL, ignoreCancelled);
    }

    /** Registers a handler with an explicit priority and cancellation policy. */
    public static <T extends Event> void subscribe(Class<T> eventClass, Consumer<T> handler, EventPriority priority, boolean ignoreCancelled) {
        Events<T> executor = new Events<>(eventClass, handler);
        Bukkit.getPluginManager().registerEvent(eventClass, executor, priority, executor, XUtils.getPlugin(), ignoreCancelled);
    }

    /** Dispatches an event and returns whether it is cancelled after dispatch, or false for a non-cancellable event. */
    public static boolean call(Event event) {
        Bukkit.getPluginManager().callEvent(event);
        return (event instanceof Cancellable cancellable) && cancellable.isCancelled();
    }

    /** Registers listeners with the plugin associated with XUtils. */
    public static void register(Listener... listeners) {
        for (Listener listener : listeners) {
            Bukkit.getPluginManager().registerEvents(listener, XUtils.getPlugin());
        }
    }

    /** Invokes this executor's handler when the event matches its registered type. */
    @Override
    public void execute(Listener listener, Event event) {
        if (eventClass.isInstance(event)) {
            handler.accept(eventClass.cast(event));
        }
    }

}
