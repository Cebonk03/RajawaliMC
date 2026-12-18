package io.papermc.reflectionrewriter.runtime;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaConversionException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public interface DefaultRulesReflectionProxy {
   Class<?> forName(String name) throws ClassNotFoundException;

   Class<?> forName(String name, boolean initialize, ClassLoader loader) throws ClassNotFoundException;

   Class<?> forName(Module module, String name);

   Field getField(Class<?> clazz, String name) throws NoSuchFieldException, SecurityException;

   Field getDeclaredField(Class<?> clazz, String name) throws NoSuchFieldException, SecurityException;

   Method getDeclaredMethod(Class<?> clazz, String name, Class<?>... parameterTypes) throws NoSuchMethodException, SecurityException;

   Method getMethod(Class<?> clazz, String name, Class<?>... parameterTypes) throws NoSuchMethodException, SecurityException;

   MethodHandle findStatic(Lookup lookup, Class<?> refc, String name, MethodType type) throws NoSuchMethodException, IllegalAccessException;

   MethodHandle findVirtual(Lookup lookup, Class<?> refc, String name, MethodType type) throws NoSuchMethodException, IllegalAccessException;

   Class<?> findClass(Lookup lookup, String targetName) throws ClassNotFoundException, IllegalAccessException;

   MethodHandle findSpecial(Lookup lookup, Class<?> refc, String name, MethodType type, Class<?> specialCaller) throws NoSuchMethodException, IllegalAccessException;

   MethodHandle findGetter(Lookup lookup, Class<?> refc, String name, Class<?> type) throws NoSuchFieldException, IllegalAccessException;

   MethodHandle findSetter(Lookup lookup, Class<?> refc, String name, Class<?> type) throws NoSuchFieldException, IllegalAccessException;

   MethodHandle findStaticGetter(Lookup lookup, Class<?> refc, String name, Class<?> type) throws NoSuchFieldException, IllegalAccessException;

   MethodHandle findStaticSetter(Lookup lookup, Class<?> refc, String name, Class<?> type) throws NoSuchFieldException, IllegalAccessException;

   MethodHandle bind(Lookup lookup, Object receiver, String name, MethodType type) throws NoSuchMethodException, IllegalAccessException;

   VarHandle findVarHandle(Lookup lookup, Class<?> recv, String name, Class<?> type) throws NoSuchFieldException, IllegalAccessException;

   VarHandle findStaticVarHandle(Lookup lookup, Class<?> decl, String name, Class<?> type) throws NoSuchFieldException, IllegalAccessException;

   CallSite metafactory(
      Lookup caller,
      String interfaceMethodName,
      MethodType factoryType,
      MethodType interfaceMethodType,
      MethodHandle implementation,
      MethodType dynamicMethodType
   ) throws LambdaConversionException;

   CallSite altMetafactory(Lookup caller, String interfaceMethodName, MethodType factoryType, Object... args) throws LambdaConversionException;

   Object getStaticFinal(Lookup lookup, String name, Class<?> type, Class<?> declaringClass);

   Object getStaticFinal(Lookup lookup, String name, Class<?> type);

   VarHandle fieldVarHandle(Lookup lookup, String name, Class<VarHandle> type, Class<?> declaringClass, Class<?> fieldType);

   VarHandle staticFieldVarHandle(Lookup lookup, String name, Class<VarHandle> type, Class<?> declaringClass, Class<?> fieldType);

   MethodType fromMethodDescriptorString(String descriptor, ClassLoader loader) throws IllegalArgumentException, TypeNotPresentException;
}
