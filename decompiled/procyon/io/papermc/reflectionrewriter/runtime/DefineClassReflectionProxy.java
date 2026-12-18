// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.reflectionrewriter.runtime;

import java.util.function.Function;
import java.lang.invoke.MethodHandles;
import java.security.CodeSource;
import java.nio.ByteBuffer;
import java.security.ProtectionDomain;

public interface DefineClassReflectionProxy
{
    Class<?> defineClass(final Object loader, final byte[] b, final int off, final int len) throws ClassFormatError;
    
    Class<?> defineClass(final Object loader, final String name, final byte[] b, final int off, final int len) throws ClassFormatError;
    
    Class<?> defineClass(final Object loader, final String name, final byte[] b, final int off, final int len, final ProtectionDomain protectionDomain) throws ClassFormatError;
    
    Class<?> defineClass(final Object loader, final String name, final ByteBuffer b, final ProtectionDomain protectionDomain) throws ClassFormatError;
    
    Class<?> defineClass(final Object secureLoader, final String name, final byte[] b, final int off, final int len, final CodeSource cs);
    
    Class<?> defineClass(final Object secureLoader, final String name, final ByteBuffer b, final CodeSource cs);
    
    Class<?> defineClass(final MethodHandles.Lookup lookup, final byte[] bytes) throws IllegalAccessException;
    
    default DefineClassReflectionProxy create(final Function<byte[], byte[]> classTransformer) {
        return new DefineClassReflectionProxyImpl(classTransformer);
    }
}
