// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.reflectionrewriter.runtime;

import java.security.SecureClassLoader;
import java.security.CodeSource;
import java.nio.ByteBuffer;
import java.security.ProtectionDomain;
import java.lang.invoke.MethodType;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.lang.invoke.MethodHandle;
import java.util.Map;
import java.lang.invoke.MethodHandles;

final class DefineClassReflectionProxyImpl implements DefineClassReflectionProxy
{
    private static final MethodHandles.Lookup LOOKUP;
    private final Map<DefineClassReflectionProxyImpl.MethodKey, MethodHandle> handles;
    private final Function<byte[], byte[]> classTransformer;
    
    DefineClassReflectionProxyImpl(final Function<byte[], byte[]> classTransformer) {
        this.handles = new ConcurrentHashMap<DefineClassReflectionProxyImpl.MethodKey, MethodHandle>();
        this.classTransformer = classTransformer;
    }
    
    @Override
    public Class<?> defineClass(final Object loader, final byte[] b, final int off, final int len) throws ClassFormatError {
        try {
            final MethodHandle handle = this.defineClassHandle(loader.getClass(), MethodType.methodType(Class.class, byte[].class, Integer.TYPE, Integer.TYPE));
            if (!(loader instanceof ClassLoader)) {
                return handle.invokeExact(loader, b, off, len);
            }
            final byte[] bytes = slice(b, off, len);
            final byte[] transformed = this.classTransformer.apply(bytes);
            return handle.invokeExact(loader, transformed, 0, transformed.length);
        }
        catch (final Throwable ex) {
            throw (RuntimeException)sneakyThrow(ex);
        }
    }
    
    @Override
    public Class<?> defineClass(final Object loader, final String name, final byte[] b, final int off, final int len) throws ClassFormatError {
        try {
            final MethodHandle handle = this.defineClassHandle(loader.getClass(), MethodType.methodType(Class.class, String.class, byte[].class, Integer.TYPE, Integer.TYPE));
            if (!(loader instanceof ClassLoader)) {
                return handle.invokeExact(loader, name, b, off, len);
            }
            final byte[] bytes = slice(b, off, len);
            final byte[] transformed = this.classTransformer.apply(bytes);
            return handle.invokeExact(loader, name, transformed, 0, transformed.length);
        }
        catch (final Throwable ex) {
            throw (RuntimeException)sneakyThrow(ex);
        }
    }
    
    @Override
    public Class<?> defineClass(final Object loader, final String name, final byte[] b, final int off, final int len, final ProtectionDomain protectionDomain) throws ClassFormatError {
        try {
            final MethodHandle handle = this.defineClassHandle(loader.getClass(), MethodType.methodType(Class.class, String.class, byte[].class, Integer.TYPE, Integer.TYPE, ProtectionDomain.class));
            if (!(loader instanceof ClassLoader)) {
                return handle.invokeExact(loader, name, b, off, len, protectionDomain);
            }
            final byte[] bytes = slice(b, off, len);
            final byte[] transformed = this.classTransformer.apply(bytes);
            return handle.invokeExact(loader, name, transformed, 0, transformed.length, protectionDomain);
        }
        catch (final Throwable ex) {
            throw (RuntimeException)sneakyThrow(ex);
        }
    }
    
    @Override
    public Class<?> defineClass(final Object loader, final String name, final ByteBuffer b, final ProtectionDomain protectionDomain) throws ClassFormatError {
        try {
            final MethodHandle handle = this.defineClassHandle(loader.getClass(), MethodType.methodType(Class.class, String.class, ByteBuffer.class, ProtectionDomain.class));
            if (!(loader instanceof ClassLoader)) {
                return handle.invokeExact(loader, name, b, protectionDomain);
            }
            final byte[] bytes = slice(b);
            final byte[] transformed = this.classTransformer.apply(bytes);
            return handle.invokeExact(loader, name, ByteBuffer.wrap(transformed), protectionDomain);
        }
        catch (final Throwable ex) {
            throw (RuntimeException)sneakyThrow(ex);
        }
    }
    
    @Override
    public Class<?> defineClass(final Object secureLoader, final String name, final byte[] b, final int off, final int len, final CodeSource cs) {
        try {
            final MethodHandle handle = this.defineClassHandle(secureLoader.getClass(), MethodType.methodType(Class.class, String.class, byte[].class, Integer.TYPE, Integer.TYPE, CodeSource.class));
            if (!(secureLoader instanceof SecureClassLoader)) {
                return handle.invokeExact(secureLoader, name, b, off, len, cs);
            }
            final byte[] bytes = slice(b, off, len);
            final byte[] transformed = this.classTransformer.apply(bytes);
            return handle.invokeExact(secureLoader, name, transformed, 0, transformed.length, cs);
        }
        catch (final Throwable ex) {
            throw (RuntimeException)sneakyThrow(ex);
        }
    }
    
    @Override
    public Class<?> defineClass(final Object secureLoader, final String name, final ByteBuffer b, final CodeSource cs) {
        try {
            final MethodHandle handle = this.defineClassHandle(secureLoader.getClass(), MethodType.methodType(Class.class, String.class, ByteBuffer.class, CodeSource.class));
            if (!(secureLoader instanceof SecureClassLoader)) {
                return handle.invokeExact(secureLoader, name, b, cs);
            }
            final byte[] bytes = slice(b);
            final byte[] transformed = this.classTransformer.apply(bytes);
            return handle.invokeExact(secureLoader, name, ByteBuffer.wrap(transformed), cs);
        }
        catch (final Throwable ex) {
            throw (RuntimeException)sneakyThrow(ex);
        }
    }
    
    @Override
    public Class<?> defineClass(final MethodHandles.Lookup lookup, final byte[] bytes) throws IllegalAccessException {
        return lookup.defineClass(this.classTransformer.apply(bytes));
    }
    
    private MethodHandle defineClassHandle(final Class<?> loaderType, final MethodType methodType) {
        return this.handles.computeIfAbsent(new DefineClassReflectionProxyImpl.MethodKey((Class)loaderType, methodType), methodKey -> {
            try {
                return MethodHandles.privateLookupIn(methodKey.owner(), DefineClassReflectionProxyImpl.LOOKUP).findVirtual(methodKey.owner(), "defineClass", methodKey.methodType()).asType(methodKey.methodType().insertParameterTypes(0, (Class<?>[])new Class[] { Object.class }));
            }
            catch (final ReflectiveOperationException ex) {
                throw new RuntimeException("Failed to lookup defineClass handle", ex);
            }
        });
    }
    
    private static byte[] slice(final byte[] bytes, final int start, final int len) {
        final byte[] ret = new byte[len];
        System.arraycopy(bytes, start, ret, 0, len);
        return ret;
    }
    
    private static byte[] slice(final ByteBuffer b) {
        final int len = b.remaining();
        final byte[] tb = new byte[len];
        if (b.hasArray()) {
            System.arraycopy(b.array(), b.position() + b.arrayOffset(), tb, 0, len);
        }
        else {
            b.get(tb);
        }
        return tb;
    }
    
    private static <X extends Throwable> X sneakyThrow(final Throwable ex) throws X, Throwable {
        throw ex;
    }
    
    static {
        LOOKUP = MethodHandles.lookup();
    }
}
