// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.executor;

import java.lang.invoke.MethodHandles;
import org.bukkit.event.EventException;
import com.destroystokyo.paper.util.SneakyThrow;
import org.bukkit.event.Listener;
import org.bukkit.event.Event;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.bukkit.plugin.EventExecutor;

@NullMarked
@ApiStatus.Internal
class MethodHandleEventExecutorTemplate implements EventExecutor
{
    private static final Method METHOD;
    private static final MethodHandle HANDLE;
    private static final Class<? extends Event> EVENT_CLASS;
    
    @Override
    public void execute(final Listener listener, final Event event) throws EventException {
        if (!MethodHandleEventExecutorTemplate.EVENT_CLASS.isInstance(event)) {
            return;
        }
        try {
            MethodHandleEventExecutorTemplate.HANDLE.invokeExact(listener, event);
        }
        catch (final Throwable t) {
            SneakyThrow.sneaky(t);
        }
    }
    
    @Override
    public String toString() {
        return "MethodHandleEventExecutorTemplate['" + String.valueOf(MethodHandleEventExecutorTemplate.METHOD) + "']";
    }
    
    static {
        final MethodHandles.Lookup lookup = MethodHandles.lookup();
        final EventExecutorFactory.ClassData classData = EventExecutorFactory.classData(lookup);
        METHOD = classData.method();
        HANDLE = classData.methodHandle();
        EVENT_CLASS = classData.eventClass();
    }
}
