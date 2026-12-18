package io.papermc.paper.pluginremap.reflect;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaConversionException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.security.CodeSource;
import java.security.ProtectionDomain;

public final class PaperReflectionHolder {
   private static PaperReflection INSTANCE;

   private PaperReflectionHolder() {
      throw new IllegalStateException();
   }

   public static void init(PaperReflection var0) {
      INSTANCE = var0;
   }

   public static Class<?> defineClass(Object var0, String var1, byte[] var2, int var3, int var4, ProtectionDomain var5) throws ClassFormatError {
      return INSTANCE.defineClass(var0, var1, var2, var3, var4, var5);
   }

   public static Field getDeclaredField(Class<?> var0, String var1) throws NoSuchFieldException, SecurityException {
      return INSTANCE.getDeclaredField(var0, var1);
   }

   public static Method getDeclaredMethod(Class<?> var0, String var1, Class<?>[] var2) throws NoSuchMethodException, SecurityException {
      return INSTANCE.getDeclaredMethod(var0, var1, var2);
   }

   public static VarHandle findVarHandle(Lookup var0, Class<?> var1, String var2, Class<?> var3) throws NoSuchFieldException, IllegalAccessException {
      return INSTANCE.findVarHandle(var0, var1, var2, var3);
   }

   public static CallSite metafactory(Lookup var0, String var1, MethodType var2, MethodType var3, MethodHandle var4, MethodType var5) throws LambdaConversionException {
      return INSTANCE.metafactory(var0, var1, var2, var3, var4, var5);
   }

   public static VarHandle staticFieldVarHandle(Lookup var0, String var1, Class<VarHandle> var2, Class<?> var3, Class<?> var4) {
      return INSTANCE.staticFieldVarHandle(var0, var1, var2, var3, var4);
   }

   public static MethodHandle findGetter(Lookup var0, Class<?> var1, String var2, Class<?> var3) throws NoSuchFieldException, IllegalAccessException {
      return INSTANCE.findGetter(var0, var1, var2, var3);
   }

   public static CallSite altMetafactory(Lookup var0, String var1, MethodType var2, Object[] var3) throws LambdaConversionException {
      return INSTANCE.altMetafactory(var0, var1, var2, var3);
   }

   public static Class<?> defineClass(Lookup var0, byte[] var1) throws IllegalAccessException {
      return INSTANCE.defineClass(var0, var1);
   }

   public static Class<?> defineClass(Object var0, String var1, ByteBuffer var2, CodeSource var3) {
      return INSTANCE.defineClass(var0, var1, var2, var3);
   }

   public static Class<?> forName(String var0) throws ClassNotFoundException {
      return INSTANCE.forName(var0);
   }

   public static Class<?> forName(String var0, boolean var1, ClassLoader var2) throws ClassNotFoundException {
      return INSTANCE.forName(var0, var1, var2);
   }

   public static Class<?> forName(Module var0, String var1) {
      return INSTANCE.forName(var0, var1);
   }

   public static Method getMethod(Class<?> var0, String var1, Class<?>[] var2) throws NoSuchMethodException, SecurityException {
      return INSTANCE.getMethod(var0, var1, var2);
   }

   public static VarHandle findStaticVarHandle(Lookup var0, Class<?> var1, String var2, Class<?> var3) throws NoSuchFieldException, IllegalAccessException {
      return INSTANCE.findStaticVarHandle(var0, var1, var2, var3);
   }

   public static Object getStaticFinal(Lookup var0, String var1, Class<?> var2, Class<?> var3) {
      return INSTANCE.getStaticFinal(var0, var1, var2, var3);
   }

   public static MethodHandle findStatic(Lookup var0, Class<?> var1, String var2, MethodType var3) throws NoSuchMethodException, IllegalAccessException {
      return INSTANCE.findStatic(var0, var1, var2, var3);
   }

   public static VarHandle fieldVarHandle(Lookup var0, String var1, Class<VarHandle> var2, Class<?> var3, Class<?> var4) {
      return INSTANCE.fieldVarHandle(var0, var1, var2, var3, var4);
   }

   public static MethodHandle findVirtual(Lookup var0, Class<?> var1, String var2, MethodType var3) throws NoSuchMethodException, IllegalAccessException {
      return INSTANCE.findVirtual(var0, var1, var2, var3);
   }

   public static MethodType fromMethodDescriptorString(String var0, ClassLoader var1) throws IllegalArgumentException, TypeNotPresentException {
      return INSTANCE.fromMethodDescriptorString(var0, var1);
   }

   public static MethodHandle findSpecial(Lookup var0, Class<?> var1, String var2, MethodType var3, Class<?> var4) throws NoSuchMethodException, IllegalAccessException {
      return INSTANCE.findSpecial(var0, var1, var2, var3, var4);
   }

   public static Class<?> defineClass(Object var0, byte[] var1, int var2, int var3) throws ClassFormatError {
      return INSTANCE.defineClass(var0, var1, var2, var3);
   }

   public static Object getStaticFinal(Lookup var0, String var1, Class<?> var2) {
      return INSTANCE.getStaticFinal(var0, var1, var2);
   }

   public static MethodHandle findSetter(Lookup var0, Class<?> var1, String var2, Class<?> var3) throws NoSuchFieldException, IllegalAccessException {
      return INSTANCE.findSetter(var0, var1, var2, var3);
   }

   public static Class<?> defineClass(Object var0, String var1, byte[] var2, int var3, int var4) throws ClassFormatError {
      return INSTANCE.defineClass(var0, var1, var2, var3, var4);
   }

   public static Class<?> findClass(Lookup var0, String var1) throws ClassNotFoundException, IllegalAccessException {
      return INSTANCE.findClass(var0, var1);
   }

   public static MethodHandle bind(Lookup var0, Object var1, String var2, MethodType var3) throws NoSuchMethodException, IllegalAccessException {
      return INSTANCE.bind(var0, var1, var2, var3);
   }

   public static Field getField(Class<?> var0, String var1) throws NoSuchFieldException, SecurityException {
      return INSTANCE.getField(var0, var1);
   }

   public static MethodHandle findStaticSetter(Lookup var0, Class<?> var1, String var2, Class<?> var3) throws NoSuchFieldException, IllegalAccessException {
      return INSTANCE.findStaticSetter(var0, var1, var2, var3);
   }

   public static MethodHandle findStaticGetter(Lookup var0, Class<?> var1, String var2, Class<?> var3) throws NoSuchFieldException, IllegalAccessException {
      return INSTANCE.findStaticGetter(var0, var1, var2, var3);
   }

   public static Class<?> defineClass(Object var0, String var1, ByteBuffer var2, ProtectionDomain var3) throws ClassFormatError {
      return INSTANCE.defineClass(var0, var1, var2, var3);
   }

   public static Class<?> defineClass(Object var0, String var1, byte[] var2, int var3, int var4, CodeSource var5) {
      return INSTANCE.defineClass(var0, var1, var2, var3, var4, var5);
   }
}
