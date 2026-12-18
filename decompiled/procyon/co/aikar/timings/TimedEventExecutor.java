// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import org.bukkit.event.EventException;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;
import java.lang.reflect.Method;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.EventExecutor;

@Deprecated(forRemoval = true)
public class TimedEventExecutor implements EventExecutor
{
    private final EventExecutor executor;
    private final Timing timings;
    
    public TimedEventExecutor(@NotNull final EventExecutor executor, @NotNull final Plugin plugin, @Nullable Method method, @NotNull final Class<? extends Event> eventClass) {
        this.executor = executor;
        if (method == null && executor.getClass().getEnclosingClass() != null) {
            method = executor.getClass().getEnclosingMethod();
        }
        String id;
        if (method != null) {
            id = method.getDeclaringClass().getName();
        }
        else {
            id = executor.getClass().getName();
        }
        final String eventName = eventClass.getSimpleName();
        final boolean verbose = "BlockPhysicsEvent".equals(eventName);
        this.timings = Timings.ofSafe(plugin, (verbose ? "## " : "") + "Event: " + id + " (" + eventName);
    }
    
    @Override
    public void execute(@NotNull final Listener listener, @NotNull final Event event) throws EventException {
        if (event.isAsynchronous() || !Timings.timingsEnabled || !Bukkit.isPrimaryThread()) {
            this.executor.execute(listener, event);
            return;
        }
        try (final Timing ignored = this.timings.startTiming()) {
            this.executor.execute(listener, event);
        }
    }
    
    @NotNull
    @Override
    public String toString() {
        return "TimedEventExecutor['" + this.executor.toString() + "']";
    }
}
