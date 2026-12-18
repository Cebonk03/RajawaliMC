/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.reflectionrewriter.runtime;

import io.papermc.reflectionrewriter.runtime.DefineClassReflectionProxyImpl;
import java.lang.invoke.MethodHandles;
import java.nio.ByteBuffer;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.util.function.Function;

public interface DefineClassReflectionProxy {
    public Class<?> defineClass(Object var1, byte[] var2, int var3, int var4) throws ClassFormatError;

    public Class<?> defineClass(Object var1, String var2, byte[] var3, int var4, int var5) throws ClassFormatError;

    public Class<?> defineClass(Object var1, String var2, byte[] var3, int var4, int var5, ProtectionDomain var6) throws ClassFormatError;

    public Class<?> defineClass(Object var1, String var2, ByteBuffer var3, ProtectionDomain var4) throws ClassFormatError;

    public Class<?> defineClass(Object var1, String var2, byte[] var3, int var4, int var5, CodeSource var6);

    public Class<?> defineClass(Object var1, String var2, ByteBuffer var3, CodeSource var4);

    public Class<?> defineClass(MethodHandles.Lookup var1, byte[] var2) throws IllegalAccessException;

    public static DefineClassReflectionProxy create(Function<byte[], byte[]> classTransformer) {
        return new DefineClassReflectionProxyImpl(classTransformer);
    }
}

