package com.hexvane.wraithbusters;

import com.hypixel.hytale.logger.HytaleLogger;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Delayed and periodic tasks for the mod.
 * <p>
 * Game 0.8 removed {@code HytaleServer.SCHEDULED_EXECUTOR}. Plugins schedule through their own
 * {@code TaskRegistry}, which cancels its tasks when the plugin shuts down and refuses new ones while the plugin is
 * not set up. The old executor never refused, so a refusal here is dropped (logged at FINE) rather than thrown into
 * a tick system or interaction. Tasks run on a pool thread; hand world work to the world with
 * {@code DeferredWorldTasks.run}.
 */
public final class WraithBustersScheduler {
    private static final HytaleLogger LOG = HytaleLogger.forEnclosingClass();

    private WraithBustersScheduler() {}

    @Nullable
    public static ScheduledFuture<?> schedule(@Nonnull Runnable task, long delay, @Nonnull TimeUnit unit) {
        WraithBustersPlugin plugin = WraithBustersPlugin.get();
        if (plugin == null) return dropped("plugin not running");
        try {
            return plugin.getTaskRegistry().schedule(quiet(task), delay, unit);
        } catch (RejectedExecutionException notRunning) {
            return dropped(notRunning.getMessage());
        }
    }

    @Nullable
    public static ScheduledFuture<?> scheduleAtFixedRate(
        @Nonnull Runnable task,
        long initialDelay,
        long period,
        @Nonnull TimeUnit unit
    ) {
        WraithBustersPlugin plugin = WraithBustersPlugin.get();
        if (plugin == null) return dropped("plugin not running");
        try {
            return plugin.getTaskRegistry().scheduleAtFixedRate(quiet(task), initialDelay, period, unit);
        } catch (RejectedExecutionException notRunning) {
            return dropped(notRunning.getMessage());
        }
    }

    /**
     * A task that hands work to a world throws {@link IllegalThreadStateException} once that world stops. The old
     * executor swallowed it; the registry logs every task failure at SEVERE. Only that case is dropped.
     */
    @Nonnull
    private static Runnable quiet(@Nonnull Runnable task) {
        return () -> {
            try {
                task.run();
            } catch (RuntimeException e) {
                Throwable cause = e instanceof IllegalThreadStateException ? e : e.getCause();
                if (!(cause instanceof IllegalThreadStateException)) throw e;
                LOG.atFine().log("WraithBusters task skipped, its world is stopping: %s", cause.getMessage());
            }
        };
    }

    @Nullable
    private static ScheduledFuture<?> dropped(@Nullable String why) {
        LOG.atFine().log("WraithBusters task not scheduled: %s", why);
        return null;
    }
}
