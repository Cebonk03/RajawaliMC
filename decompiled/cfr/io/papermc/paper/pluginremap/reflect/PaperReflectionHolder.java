/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.pluginremap.reflect;

import io.papermc.paper.pluginremap.reflect.PaperReflection;
import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaConversionException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.security.CodeSource;
import java.security.ProtectionDomain;

public final class PaperReflectionHolder {
    private static PaperReflection INSTANCE;
    private static transient /* synthetic */ String VyNcPbwBUJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperReflectionHolder() {
        throw new IllegalStateException();
    }

    public static void init(PaperReflection paperReflection) {
        INSTANCE = paperReflection;
    }

    public static Class<?> defineClass(Object object, String string, byte[] byArray, int n, int n2, ProtectionDomain protectionDomain) throws ClassFormatError {
        return INSTANCE.defineClass(object, string, byArray, n, n2, protectionDomain);
    }

    public static Field getDeclaredField(Class<?> clazz, String string) throws NoSuchFieldException, SecurityException {
        return INSTANCE.getDeclaredField(clazz, string);
    }

    public static Method getDeclaredMethod(Class<?> clazz, String string, Class<?>[] classArray) throws NoSuchMethodException, SecurityException {
        return INSTANCE.getDeclaredMethod(clazz, string, classArray);
    }

    public static VarHandle findVarHandle(MethodHandles.Lookup lookup, Class<?> clazz, String string, Class<?> clazz2) throws NoSuchFieldException, IllegalAccessException {
        return INSTANCE.findVarHandle(lookup, clazz, string, clazz2);
    }

    public static CallSite metafactory(MethodHandles.Lookup lookup, String string, MethodType methodType, MethodType methodType2, MethodHandle methodHandle, MethodType methodType3) throws LambdaConversionException {
        return INSTANCE.metafactory(lookup, string, methodType, methodType2, methodHandle, methodType3);
    }

    public static VarHandle staticFieldVarHandle(MethodHandles.Lookup lookup, String string, Class<VarHandle> clazz, Class<?> clazz2, Class<?> clazz3) {
        return INSTANCE.staticFieldVarHandle(lookup, string, clazz, clazz2, clazz3);
    }

    public static MethodHandle findGetter(MethodHandles.Lookup lookup, Class<?> clazz, String string, Class<?> clazz2) throws NoSuchFieldException, IllegalAccessException {
        return INSTANCE.findGetter(lookup, clazz, string, clazz2);
    }

    public static CallSite altMetafactory(MethodHandles.Lookup lookup, String string, MethodType methodType, Object[] objectArray) throws LambdaConversionException {
        return INSTANCE.altMetafactory(lookup, string, methodType, objectArray);
    }

    public static Class<?> defineClass(MethodHandles.Lookup lookup, byte[] byArray) throws IllegalAccessException {
        return INSTANCE.defineClass(lookup, byArray);
    }

    public static Class<?> defineClass(Object object, String string, ByteBuffer byteBuffer, CodeSource codeSource) {
        return INSTANCE.defineClass(object, string, byteBuffer, codeSource);
    }

    public static Class<?> forName(String string) throws ClassNotFoundException {
        return INSTANCE.forName(string);
    }

    public static Class<?> forName(String string, boolean bl, ClassLoader classLoader) throws ClassNotFoundException {
        return INSTANCE.forName(string, bl, classLoader);
    }

    public static Class<?> forName(Module module, String string) {
        return INSTANCE.forName(module, string);
    }

    public static Method getMethod(Class<?> clazz, String string, Class<?>[] classArray) throws NoSuchMethodException, SecurityException {
        return INSTANCE.getMethod(clazz, string, classArray);
    }

    public static VarHandle findStaticVarHandle(MethodHandles.Lookup lookup, Class<?> clazz, String string, Class<?> clazz2) throws NoSuchFieldException, IllegalAccessException {
        return INSTANCE.findStaticVarHandle(lookup, clazz, string, clazz2);
    }

    public static Object getStaticFinal(MethodHandles.Lookup lookup, String string, Class<?> clazz, Class<?> clazz2) {
        return INSTANCE.getStaticFinal(lookup, string, clazz, clazz2);
    }

    public static MethodHandle findStatic(MethodHandles.Lookup lookup, Class<?> clazz, String string, MethodType methodType) throws NoSuchMethodException, IllegalAccessException {
        return INSTANCE.findStatic(lookup, clazz, string, methodType);
    }

    public static VarHandle fieldVarHandle(MethodHandles.Lookup lookup, String string, Class<VarHandle> clazz, Class<?> clazz2, Class<?> clazz3) {
        return INSTANCE.fieldVarHandle(lookup, string, clazz, clazz2, clazz3);
    }

    public static MethodHandle findVirtual(MethodHandles.Lookup lookup, Class<?> clazz, String string, MethodType methodType) throws NoSuchMethodException, IllegalAccessException {
        return INSTANCE.findVirtual(lookup, clazz, string, methodType);
    }

    public static MethodType fromMethodDescriptorString(String string, ClassLoader classLoader) throws IllegalArgumentException, TypeNotPresentException {
        return INSTANCE.fromMethodDescriptorString(string, classLoader);
    }

    public static MethodHandle findSpecial(MethodHandles.Lookup lookup, Class<?> clazz, String string, MethodType methodType, Class<?> clazz2) throws NoSuchMethodException, IllegalAccessException {
        return INSTANCE.findSpecial(lookup, clazz, string, methodType, clazz2);
    }

    public static Class<?> defineClass(Object object, byte[] byArray, int n, int n2) throws ClassFormatError {
        return INSTANCE.defineClass(object, byArray, n, n2);
    }

    public static Object getStaticFinal(MethodHandles.Lookup lookup, String string, Class<?> clazz) {
        return INSTANCE.getStaticFinal(lookup, string, clazz);
    }

    public static MethodHandle findSetter(MethodHandles.Lookup lookup, Class<?> clazz, String string, Class<?> clazz2) throws NoSuchFieldException, IllegalAccessException {
        return INSTANCE.findSetter(lookup, clazz, string, clazz2);
    }

    public static Class<?> defineClass(Object object, String string, byte[] byArray, int n, int n2) throws ClassFormatError {
        return INSTANCE.defineClass(object, string, byArray, n, n2);
    }

    public static Class<?> findClass(MethodHandles.Lookup lookup, String string) throws ClassNotFoundException, IllegalAccessException {
        return INSTANCE.findClass(lookup, string);
    }

    public static MethodHandle bind(MethodHandles.Lookup lookup, Object object, String string, MethodType methodType) throws NoSuchMethodException, IllegalAccessException {
        return INSTANCE.bind(lookup, object, string, methodType);
    }

    public static Field getField(Class<?> clazz, String string) throws NoSuchFieldException, SecurityException {
        return INSTANCE.getField(clazz, string);
    }

    public static MethodHandle findStaticSetter(MethodHandles.Lookup lookup, Class<?> clazz, String string, Class<?> clazz2) throws NoSuchFieldException, IllegalAccessException {
        return INSTANCE.findStaticSetter(lookup, clazz, string, clazz2);
    }

    public static MethodHandle findStaticGetter(MethodHandles.Lookup lookup, Class<?> clazz, String string, Class<?> clazz2) throws NoSuchFieldException, IllegalAccessException {
        return INSTANCE.findStaticGetter(lookup, clazz, string, clazz2);
    }

    public static Class<?> defineClass(Object object, String string, ByteBuffer byteBuffer, ProtectionDomain protectionDomain) throws ClassFormatError {
        return INSTANCE.defineClass(object, string, byteBuffer, protectionDomain);
    }

    public static Class<?> defineClass(Object object, String string, byte[] byArray, int n, int n2, CodeSource codeSource) {
        return INSTANCE.defineClass(object, string, byArray, n, n2, codeSource);
    }
}

