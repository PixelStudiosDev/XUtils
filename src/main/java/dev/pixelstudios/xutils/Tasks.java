package dev.pixelstudios.xutils;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Helpers for scheduling synchronous and asynchronous Bukkit tasks. */
@UtilityClass
public class Tasks {

    private static final Set<CompletableFuture<Void>> PENDING = ConcurrentHashMap.newKeySet();

    /** Schedules a task on the server thread for the next tick. */
    public static BukkitTask sync(Runnable task) {
        return Bukkit.getScheduler().runTask(XUtils.getPlugin(), task);
    }

    /** Schedules a task asynchronously for the next tick. */
    public static BukkitTask async(Runnable task) {
        return Bukkit.getScheduler().runTaskAsynchronously(XUtils.getPlugin(), task);
    }

    /** Schedules a task on the server thread after a delay in ticks. */
    public static BukkitTask later(Runnable task, long delay) {
        return Bukkit.getScheduler().runTaskLater(XUtils.getPlugin(), task, delay);
    }

    /** Schedules a task asynchronously after a delay in ticks. */
    public static BukkitTask laterAsync(Runnable task, long delay) {
        return Bukkit.getScheduler().runTaskLaterAsynchronously(XUtils.getPlugin(), task, delay);
    }

    /** Completes a future after the specified number of server ticks. */
    public static CompletableFuture<Void> delay(long ticks) {
        return schedule(() -> true, runnable -> later(runnable, ticks));
    }

    /** Repeats a task on the server thread after an initial delay and period, in ticks. */
    public static BukkitTask repeat(Runnable task, long delay, long period) {
        return Bukkit.getScheduler().runTaskTimer(XUtils.getPlugin(), task, delay, period);
    }

    /** Repeats a task asynchronously after an initial delay and period, in ticks. */
    public static BukkitTask repeatAsync(Runnable task, long delay, long period) {
        return Bukkit.getScheduler().runTaskTimerAsynchronously(XUtils.getPlugin(), task, delay, period);
    }

    /** Repeats a task on the server thread while {@code condition} returns true. */
    public static CompletableFuture<Void> repeat(Runnable task, long delay, long period, Supplier<Boolean> condition) {
        return schedule(() -> {
            if (!condition.get()) return true;
            task.run();
            return false;
        }, runnable -> repeat(runnable, delay, period));
    }

    /** Repeats a task asynchronously while {@code condition} returns true. */
    public static CompletableFuture<Void> repeatAsync(Runnable task, long delay, long period, Supplier<Boolean> condition) {
        return schedule(() -> {
            if (!condition.get()) return true;
            task.run();
            return false;
        }, runnable -> repeatAsync(runnable, delay, period));
    }

    /**
     * Runs a task a fixed number of times on the server thread.
     *
     * @throws IllegalArgumentException if {@code times} is negative
     */
    public static CompletableFuture<Void> repeatTimes(Runnable task, long delay, long period, int times) {
        return repeatTimes(task, delay, period, times, false);
    }

    /**
     * Runs a task a fixed number of times asynchronously.
     *
     * @throws IllegalArgumentException if {@code times} is negative
     */
    public static CompletableFuture<Void> repeatAsyncTimes(Runnable task, long delay, long period, int times) {
        return repeatTimes(task, delay, period, times, true);
    }

    /** Processes each element in order on the server thread, one element per scheduled run. */
    public static <T> CompletableFuture<Void> forEach(Iterable<T> iterable, BiConsumer<Integer, T> consumer, long delay, long period) {
        Iterator<T> iterator = iterable.iterator();

        return schedule(new Supplier<Boolean>() {
            int index = 0;

            @Override
            public Boolean get() {
                if (!iterator.hasNext()) return true;

                T item = iterator.next();
                consumer.accept(index++, item);

                return !iterator.hasNext();
            }
        }, runnable -> repeat(runnable, delay, period));
    }

    /** Cancels pending tasks scheduled by this utility and all plugin scheduler tasks. */
    public static void cancelAll() {
        for (CompletableFuture<Void> future : PENDING) {
            future.cancel(false);
        }

        Bukkit.getScheduler().cancelTasks(XUtils.getPlugin());
    }

    private static CompletableFuture<Void> repeatTimes(Runnable task, long delay, long period, int times, boolean async) {
        if (times < 0) throw new IllegalArgumentException("times must be non-negative");
        if (times == 0) return CompletableFuture.completedFuture(null);

        return schedule(new Supplier<Boolean>() {
            private int remaining = times;

            @Override
            public Boolean get() {
                task.run();
                return --remaining == 0;
            }
        }, runnable -> async ? repeatAsync(runnable, delay, period) : repeat(runnable, delay, period));
    }

    private static CompletableFuture<Void> schedule(Supplier<Boolean> task, Function<Runnable, BukkitTask> scheduler) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        PENDING.add(future);
        future.whenComplete((result, error) -> PENDING.remove(future));

        try {
            BukkitTask scheduled = scheduler.apply(() -> {
                if (future.isDone()) return;
                try {
                    if (task.get()) future.complete(null);
                } catch (Throwable error) {
                    future.completeExceptionally(error);
                }
            });

            future.whenComplete((result, error) -> scheduled.cancel());
        } catch (Throwable error) {
            future.completeExceptionally(error);
        }

        return future;
    }

}
