/*
 * Decompiled with CFR 0.152.
 */
package co.aikar.timings;

import co.aikar.timings.Timing;
import co.aikar.timings.Timings;
import java.lang.reflect.Method;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true)
public class TimedEventExecutor
implements EventExecutor {
    private final EventExecutor executor;
    private final Timing timings;
    private static transient /* synthetic */ String YbKCcWvUFI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TimedEventExecutor(@NotNull EventExecutor executor, @NotNull Plugin plugin, @Nullable Method method, @NotNull Class<? extends Event> eventClass) {
        this.executor = executor;
        if (method == null && executor.getClass().getEnclosingClass() != null) {
            method = executor.getClass().getEnclosingMethod();
        }
        String id = method != null ? method.getDeclaringClass().getName() : executor.getClass().getName();
        String eventName = eventClass.getSimpleName();
        boolean verbose = "BlockPhysicsEvent".equals(eventName);
        this.timings = Timings.ofSafe(plugin, (verbose ? "## " : "") + "Event: " + id + " (" + eventName + ")");
    }

    @Override
    public void execute(@NotNull Listener listener, @NotNull Event event) throws EventException {
        if (event.isAsynchronous() || !Timings.timingsEnabled || !Bukkit.isPrimaryThread()) {
            this.executor.execute(listener, event);
            return;
        }
        try (Timing ignored = this.timings.startTiming();){
            this.executor.execute(listener, event);
        }
    }

    @NotNull
    public String toString() {
        return "TimedEventExecutor['" + this.executor.toString() + "']";
    }
}

