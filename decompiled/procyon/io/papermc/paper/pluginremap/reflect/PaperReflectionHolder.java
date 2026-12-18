// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.pluginremap.reflect;

import java.security.CodeSource;
import java.nio.ByteBuffer;
import java.lang.invoke.LambdaConversionException;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.security.ProtectionDomain;

public final class PaperReflectionHolder
{
    private static PaperReflection INSTANCE;
    
    private PaperReflectionHolder() {
        throw new IllegalStateException();
    }
    
    public static void init(final PaperReflection instance) {
        PaperReflectionHolder.INSTANCE = instance;
    }
    
    public static Class<?> defineClass(final Object loader, final String name, final byte[] b, final int off, final int len, final ProtectionDomain protectionDomain) throws ClassFormatError {
        return PaperReflectionHolder.INSTANCE.defineClass(loader, name, b, off, len, protectionDomain);
    }
    
    public static Field getDeclaredField(final Class<?> clazz, final String name) throws NoSuchFieldException, SecurityException {
        return PaperReflectionHolder.INSTANCE.getDeclaredField(clazz, name);
    }
    
    public static Method getDeclaredMethod(final Class<?> clazz, final String name, final Class<?>[] parameterTypes) throws NoSuchMethodException, SecurityException {
        return PaperReflectionHolder.INSTANCE.getDeclaredMethod(clazz, name, parameterTypes);
    }
    
    public static VarHandle findVarHandle(final MethodHandles.Lookup lookup, final Class<?> recv, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.findVarHandle(lookup, recv, name, type);
    }
    
    public static CallSite metafactory(final MethodHandles.Lookup caller, final String interfaceMethodName, final MethodType factoryType, final MethodType interfaceMethodType, final MethodHandle implementation, final MethodType dynamicMethodType) throws LambdaConversionException {
        return PaperReflectionHolder.INSTANCE.metafactory(caller, interfaceMethodName, factoryType, interfaceMethodType, implementation, dynamicMethodType);
    }
    
    public static VarHandle staticFieldVarHandle(final MethodHandles.Lookup lookup, final String name, final Class<VarHandle> type, final Class<?> declaringClass, final Class<?> fieldType) {
        return PaperReflectionHolder.INSTANCE.staticFieldVarHandle(lookup, name, type, declaringClass, fieldType);
    }
    
    public static MethodHandle findGetter(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.findGetter(lookup, refc, name, type);
    }
    
    public static CallSite altMetafactory(final MethodHandles.Lookup caller, final String interfaceMethodName, final MethodType factoryType, final Object[] args) throws LambdaConversionException {
        return PaperReflectionHolder.INSTANCE.altMetafactory(caller, interfaceMethodName, factoryType, args);
    }
    
    public static Class<?> defineClass(final MethodHandles.Lookup lookup, final byte[] bytes) throws IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.defineClass(lookup, bytes);
    }
    
    public static Class<?> defineClass(final Object secureLoader, final String name, final ByteBuffer b, final CodeSource cs) {
        return PaperReflectionHolder.INSTANCE.defineClass(secureLoader, name, b, cs);
    }
    
    public static Class<?> forName(final String name) throws ClassNotFoundException {
        return PaperReflectionHolder.INSTANCE.forName(name);
    }
    
    public static Class<?> forName(final String name, final boolean initialize, final ClassLoader loader) throws ClassNotFoundException {
        return PaperReflectionHolder.INSTANCE.forName(name, initialize, loader);
    }
    
    public static Class<?> forName(final Module module, final String name) {
        return PaperReflectionHolder.INSTANCE.forName(module, name);
    }
    
    public static Method getMethod(final Class<?> clazz, final String name, final Class<?>[] parameterTypes) throws NoSuchMethodException, SecurityException {
        return PaperReflectionHolder.INSTANCE.getMethod(clazz, name, parameterTypes);
    }
    
    public static VarHandle findStaticVarHandle(final MethodHandles.Lookup lookup, final Class<?> decl, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.findStaticVarHandle(lookup, decl, name, type);
    }
    
    public static Object getStaticFinal(final MethodHandles.Lookup lookup, final String name, final Class<?> type, final Class<?> declaringClass) {
        return PaperReflectionHolder.INSTANCE.getStaticFinal(lookup, name, type, declaringClass);
    }
    
    public static MethodHandle findStatic(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final MethodType type) throws NoSuchMethodException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.findStatic(lookup, refc, name, type);
    }
    
    public static VarHandle fieldVarHandle(final MethodHandles.Lookup lookup, final String name, final Class<VarHandle> type, final Class<?> declaringClass, final Class<?> fieldType) {
        return PaperReflectionHolder.INSTANCE.fieldVarHandle(lookup, name, type, declaringClass, fieldType);
    }
    
    public static MethodHandle findVirtual(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final MethodType type) throws NoSuchMethodException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.findVirtual(lookup, refc, name, type);
    }
    
    public static MethodType fromMethodDescriptorString(final String descriptor, final ClassLoader loader) throws IllegalArgumentException, TypeNotPresentException {
        return PaperReflectionHolder.INSTANCE.fromMethodDescriptorString(descriptor, loader);
    }
    
    public static MethodHandle findSpecial(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final MethodType type, final Class<?> specialCaller) throws NoSuchMethodException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.findSpecial(lookup, refc, name, type, specialCaller);
    }
    
    public static Class<?> defineClass(final Object loader, final byte[] b, final int off, final int len) throws ClassFormatError {
        return PaperReflectionHolder.INSTANCE.defineClass(loader, b, off, len);
    }
    
    public static Object getStaticFinal(final MethodHandles.Lookup lookup, final String name, final Class<?> type) {
        return PaperReflectionHolder.INSTANCE.getStaticFinal(lookup, name, type);
    }
    
    public static MethodHandle findSetter(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.findSetter(lookup, refc, name, type);
    }
    
    public static Class<?> defineClass(final Object loader, final String name, final byte[] b, final int off, final int len) throws ClassFormatError {
        return PaperReflectionHolder.INSTANCE.defineClass(loader, name, b, off, len);
    }
    
    public static Class<?> findClass(final MethodHandles.Lookup lookup, final String targetName) throws ClassNotFoundException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.findClass(lookup, targetName);
    }
    
    public static MethodHandle bind(final MethodHandles.Lookup lookup, final Object receiver, final String name, final MethodType type) throws NoSuchMethodException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.bind(lookup, receiver, name, type);
    }
    
    public static Field getField(final Class<?> clazz, final String name) throws NoSuchFieldException, SecurityException {
        return PaperReflectionHolder.INSTANCE.getField(clazz, name);
    }
    
    public static MethodHandle findStaticSetter(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.findStaticSetter(lookup, refc, name, type);
    }
    
    public static MethodHandle findStaticGetter(final MethodHandles.Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
        return PaperReflectionHolder.INSTANCE.findStaticGetter(lookup, refc, name, type);
    }
    
    public static Class<?> defineClass(final Object loader, final String name, final ByteBuffer b, final ProtectionDomain protectionDomain) throws ClassFormatError {
        return PaperReflectionHolder.INSTANCE.defineClass(loader, name, b, protectionDomain);
    }
    
    public static Class<?> defineClass(final Object secureLoader, final String name, final byte[] b, final int off, final int len, final CodeSource cs) {
        return PaperReflectionHolder.INSTANCE.defineClass(secureLoader, name, b, off, len, cs);
    }
}
