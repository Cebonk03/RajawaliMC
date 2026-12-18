/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.reflectionrewriter.runtime;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaConversionException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public interface DefaultRulesReflectionProxy {
    public Class<?> forName(String var1) throws ClassNotFoundException;

    public Class<?> forName(String var1, boolean var2, ClassLoader var3) throws ClassNotFoundException;

    public Class<?> forName(Module var1, String var2);

    public Field getField(Class<?> var1, String var2) throws NoSuchFieldException, SecurityException;

    public Field getDeclaredField(Class<?> var1, String var2) throws NoSuchFieldException, SecurityException;

    public Method getDeclaredMethod(Class<?> var1, String var2, Class<?> ... var3) throws NoSuchMethodException, SecurityException;

    public Method getMethod(Class<?> var1, String var2, Class<?> ... var3) throws NoSuchMethodException, SecurityException;

    public MethodHandle findStatic(MethodHandles.Lookup var1, Class<?> var2, String var3, MethodType var4) throws NoSuchMethodException, IllegalAccessException;

    public MethodHandle findVirtual(MethodHandles.Lookup var1, Class<?> var2, String var3, MethodType var4) throws NoSuchMethodException, IllegalAccessException;

    public Class<?> findClass(MethodHandles.Lookup var1, String var2) throws ClassNotFoundException, IllegalAccessException;

    public MethodHandle findSpecial(MethodHandles.Lookup var1, Class<?> var2, String var3, MethodType var4, Class<?> var5) throws NoSuchMethodException, IllegalAccessException;

    public MethodHandle findGetter(MethodHandles.Lookup var1, Class<?> var2, String var3, Class<?> var4) throws NoSuchFieldException, IllegalAccessException;

    public MethodHandle findSetter(MethodHandles.Lookup var1, Class<?> var2, String var3, Class<?> var4) throws NoSuchFieldException, IllegalAccessException;

    public MethodHandle findStaticGetter(MethodHandles.Lookup var1, Class<?> var2, String var3, Class<?> var4) throws NoSuchFieldException, IllegalAccessException;

    public MethodHandle findStaticSetter(MethodHandles.Lookup var1, Class<?> var2, String var3, Class<?> var4) throws NoSuchFieldException, IllegalAccessException;

    public MethodHandle bind(MethodHandles.Lookup var1, Object var2, String var3, MethodType var4) throws NoSuchMethodException, IllegalAccessException;

    public VarHandle findVarHandle(MethodHandles.Lookup var1, Class<?> var2, String var3, Class<?> var4) throws NoSuchFieldException, IllegalAccessException;

    public VarHandle findStaticVarHandle(MethodHandles.Lookup var1, Class<?> var2, String var3, Class<?> var4) throws NoSuchFieldException, IllegalAccessException;

    public CallSite metafactory(MethodHandles.Lookup var1, String var2, MethodType var3, MethodType var4, MethodHandle var5, MethodType var6) throws LambdaConversionException;

    public CallSite altMetafactory(MethodHandles.Lookup var1, String var2, MethodType var3, Object ... var4) throws LambdaConversionException;

    public Object getStaticFinal(MethodHandles.Lookup var1, String var2, Class<?> var3, Class<?> var4);

    public Object getStaticFinal(MethodHandles.Lookup var1, String var2, Class<?> var3);

    public VarHandle fieldVarHandle(MethodHandles.Lookup var1, String var2, Class<VarHandle> var3, Class<?> var4, Class<?> var5);

    public VarHandle staticFieldVarHandle(MethodHandles.Lookup var1, String var2, Class<VarHandle> var3, Class<?> var4, Class<?> var5);

    public MethodType fromMethodDescriptorString(String var1, ClassLoader var2) throws IllegalArgumentException, TypeNotPresentException;
}

