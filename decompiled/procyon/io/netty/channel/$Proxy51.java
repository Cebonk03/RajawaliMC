// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

final class $Proxy51 extends Proxy implements Skip
{
    private static final Method m0;
    private static final Method m1;
    private static final Method m2;
    private static final Method m3;
    
    public $Proxy51(final InvocationHandler h) {
        super(h);
    }
    
    @Override
    public final int hashCode() {
        try {
            return (int)super.h.invoke(this, $Proxy51.m0, null);
        }
        catch (final Error | RuntimeException ex) {
            throw ex;
        }
        catch (final Throwable undeclaredThrowable) {
            throw new UndeclaredThrowableException(undeclaredThrowable);
        }
    }
    
    @Override
    public final boolean equals(final Object o) {
        try {
            return (boolean)super.h.invoke(this, $Proxy51.m1, new Object[] { o });
        }
        catch (final Error | RuntimeException ex) {
            throw ex;
        }
        catch (final Throwable undeclaredThrowable) {
            throw new UndeclaredThrowableException(undeclaredThrowable);
        }
    }
    
    @Override
    public final String toString() {
        try {
            return (String)super.h.invoke(this, $Proxy51.m2, null);
        }
        catch (final Error | RuntimeException ex) {
            throw ex;
        }
        catch (final Throwable undeclaredThrowable) {
            throw new UndeclaredThrowableException(undeclaredThrowable);
        }
    }
    
    @Override
    public final Class annotationType() {
        try {
            return (Class)super.h.invoke(this, $Proxy51.m3, null);
        }
        catch (final Error | RuntimeException ex) {
            throw ex;
        }
        catch (final Throwable undeclaredThrowable) {
            throw new UndeclaredThrowableException(undeclaredThrowable);
        }
    }
    
    static {
        final ClassLoader classLoader = $Proxy51.class.getClassLoader();
        try {
            m0 = Class.forName("java.lang.Object", false, classLoader).getMethod("hashCode", (Class<?>[])new Class[0]);
            m1 = Class.forName("java.lang.Object", false, classLoader).getMethod("equals", Class.forName("java.lang.Object", false, classLoader));
            m2 = Class.forName("java.lang.Object", false, classLoader).getMethod("toString", (Class<?>[])new Class[0]);
            m3 = Class.forName("io.netty.channel.ChannelHandlerMask$Skip", false, classLoader).getMethod("annotationType", (Class<?>[])new Class[0]);
        }
        catch (final NoSuchMethodException ex) {
            throw new NoSuchMethodError(ex.getMessage());
        }
        catch (final ClassNotFoundException ex2) {
            throw new NoClassDefFoundError(ex2.getMessage());
        }
    }
    
    private static MethodHandles.Lookup proxyClassLookup(final MethodHandles.Lookup lookup) throws IllegalAccessException {
        if (lookup.lookupClass() == Proxy.class && lookup.hasFullPrivilegeAccess()) {
            return MethodHandles.lookup();
        }
        throw new IllegalAccessException(lookup.toString());
    }
}
