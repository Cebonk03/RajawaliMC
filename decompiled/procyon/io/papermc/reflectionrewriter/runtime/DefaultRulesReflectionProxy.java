// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.reflectionrewriter.runtime;

import java.lang.invoke.LambdaConversionException;
import java.lang.invoke.CallSite;
import java.lang.invoke.VarHandle;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

public interface DefaultRulesReflectionProxy
{
    Class<?> forName(final String name) throws ClassNotFoundException;
    
    Class<?> forName(final String name, final boolean initialize, final ClassLoader loader) throws ClassNotFoundException;
    
    Class<?> forName(final Module module, final String name);
    
    Field getField(final Class<?> clazz, final String name) throws NoSuchFieldException, SecurityException;
    
    Field getDeclaredField(final Class<?> clazz, final String name) throws NoSuchFieldException, SecurityException;
    
    Method getDeclaredMethod(final Class<?> clazz, final String name, final Class<?>... parameterTypes) throws NoSuchMethodException, SecurityException;
    
    Method getMethod(final Class<?> clazz, final String name, final Class<?>... parameterTypes) throws NoSuchMethodException, SecurityException;
    
    MethodHandle findStatic(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final MethodType type) throws NoSuchMethodException, IllegalAccessException;
    
    MethodHandle findVirtual(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final MethodType type) throws NoSuchMethodException, IllegalAccessException;
    
    Class<?> findClass(final MethodHandles.Lookup lookup, final String targetName) throws ClassNotFoundException, IllegalAccessException;
    
    MethodHandle findSpecial(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final MethodType type, final Class<?> specialCaller) throws NoSuchMethodException, IllegalAccessException;
    
    MethodHandle findGetter(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException;
    
    MethodHandle findSetter(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException;
    
    MethodHandle findStaticGetter(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException;
    
    MethodHandle findStaticSetter(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException;
    
    MethodHandle bind(final MethodHandles.Lookup lookup, final Object receiver, final String name, final MethodType type) throws NoSuchMethodException, IllegalAccessException;
    
    VarHandle findVarHandle(final MethodHandles.Lookup lookup, final Class<?> recv, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException;
    
    VarHandle findStaticVarHandle(final MethodHandles.Lookup lookup, final Class<?> decl, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException;
    
    CallSite metafactory(final MethodHandles.Lookup caller, final String interfaceMethodName, final MethodType factoryType, final MethodType interfaceMethodType, final MethodHandle implementation, final MethodType dynamicMethodType) throws LambdaConversionException;
    
    CallSite altMetafactory(final MethodHandles.Lookup caller, final String interfaceMethodName, final MethodType factoryType, final Object... args) throws LambdaConversionException;
    
    Object getStaticFinal(final MethodHandles.Lookup lookup, final String name, final Class<?> type, final Class<?> declaringClass);
    
    Object getStaticFinal(final MethodHandles.Lookup lookup, final String name, final Class<?> type);
    
    VarHandle fieldVarHandle(final MethodHandles.Lookup lookup, final String name, final Class<VarHandle> type, final Class<?> declaringClass, final Class<?> fieldType);
    
    VarHandle staticFieldVarHandle(final MethodHandles.Lookup lookup, final String name, final Class<VarHandle> type, final Class<?> declaringClass, final Class<?> fieldType);
    
    MethodType fromMethodDescriptorString(final String descriptor, final ClassLoader loader) throws IllegalArgumentException, TypeNotPresentException;
}
