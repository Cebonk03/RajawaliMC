// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.executor;

import java.io.IOException;
import java.util.Objects;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import org.bukkit.event.Listener;
import java.lang.reflect.Modifier;
import java.lang.invoke.MethodHandles;
import java.util.List;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.event.Event;
import java.lang.reflect.Method;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public final class EventExecutorFactory
{
    private static final byte[] TEMPLATE_CLASS_BYTES;
    
    private EventExecutorFactory() {
    }
    
    public static EventExecutor create(final Method method, final Class<? extends Event> eventClass) {
        final List<?> classData = List.of(method, (Object)eventClass);
        try {
            final MethodHandles.Lookup newClass = MethodHandles.lookup().defineHiddenClassWithClassData(EventExecutorFactory.TEMPLATE_CLASS_BYTES, classData, true, new MethodHandles.Lookup.ClassOption[0]);
            return (EventExecutor)newClass.lookupClass().asSubclass(EventExecutor.class).getDeclaredConstructor((Class<?>[])new Class[0]).newInstance(new Object[0]);
        }
        catch (final ReflectiveOperationException e) {
            throw new AssertionError((Object)e);
        }
    }
    
    static ClassData classData(final MethodHandles.Lookup lookup) {
        try {
            final Method method = MethodHandles.classDataAt(lookup, "_", Method.class, 0);
            MethodHandle mh = lookup.unreflect(method);
            if (Modifier.isStatic(method.getModifiers())) {
                mh = MethodHandles.dropArguments(mh, 0, (Class<?>[])new Class[] { Listener.class });
            }
            mh = mh.asType(MethodType.methodType(Void.TYPE, Listener.class, Event.class));
            final Class<?> eventClass = MethodHandles.classDataAt(lookup, "_", Class.class, 1);
            return new ClassData(method, mh, eventClass.asSubclass(Event.class));
        }
        catch (final ReflectiveOperationException e) {
            throw new AssertionError((Object)e);
        }
    }
    
    static {
        try (final InputStream is = EventExecutorFactory.class.getResourceAsStream("MethodHandleEventExecutorTemplate.class")) {
            TEMPLATE_CLASS_BYTES = Objects.requireNonNull(is, "template class is missing").readAllBytes();
        }
        catch (final IOException e) {
            throw new AssertionError((Object)e);
        }
    }
    
    record ClassData(Method method, MethodHandle methodHandle, Class<? extends Event> eventClass) {}
}
