package io.papermc.reflectionrewriter.runtime;

import java.lang.StackWalker.Option;
import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantBootstraps;
import java.lang.invoke.LambdaConversionException;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

public abstract class AbstractDefaultRulesReflectionProxy implements DefaultRulesReflectionProxy {
   protected AbstractDefaultRulesReflectionProxy() {
   }

   protected abstract String mapClassName(String name);

   protected abstract String mapDeclaredMethodName(Class<?> clazz, String name, Class<?>... parameterTypes);

   protected abstract String mapMethodName(Class<?> clazz, String name, Class<?>... parameterTypes);

   protected abstract String mapDeclaredFieldName(Class<?> clazz, String name);

   protected abstract String mapFieldName(Class<?> clazz, String name);

   protected final String mapClassOrArrayName(final String name) {
      Objects.requireNonNull(name, "name");
      if (name.isBlank()) {
         return name;
      }

      if (name.charAt(0) == '[') {
         int last = name.lastIndexOf(91);

         try {
            if (name.charAt(last + 1) == 'L') {
               String cls = name.substring(last + 2, name.length() - 1);
               return name.substring(0, last + 2) + this.mapClassName(cls) + ";";
            } else {
               return name;
            }
         } catch (IndexOutOfBoundsException ex) {
            return name;
         }
      } else {
         return this.mapClassName(name);
      }
   }

   private static ClassLoader callerClassLoader() {
      return StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE)
         .walk(stream -> stream.skip(3L).findFirst().map(frame -> frame.getDeclaringClass().getClassLoader()).orElseThrow());
   }

   @Override
   public Class<?> forName(final String name) throws ClassNotFoundException {
      return Class.forName(this.mapClassOrArrayName(name), true, callerClassLoader());
   }

   @Override
   public Class<?> forName(final String name, final boolean initialize, final ClassLoader loader) throws ClassNotFoundException {
      return Class.forName(this.mapClassOrArrayName(name), initialize, loader);
   }

   @Override
   public Class<?> forName(final Module module, final String name) {
      return Class.forName(module, this.mapClassOrArrayName(name));
   }

   @Override
   public Field getField(final Class<?> clazz, final String name) throws NoSuchFieldException, SecurityException {
      return clazz.getField(this.mapFieldName(clazz, name));
   }

   @Override
   public Field getDeclaredField(final Class<?> clazz, final String name) throws NoSuchFieldException, SecurityException {
      return clazz.getDeclaredField(this.mapDeclaredFieldName(clazz, name));
   }

   @Override
   public Method getDeclaredMethod(final Class<?> clazz, final String name, final Class<?>... parameterTypes) throws NoSuchMethodException, SecurityException {
      return clazz.getDeclaredMethod(this.mapDeclaredMethodName(clazz, name, parameterTypes), parameterTypes);
   }

   @Override
   public Method getMethod(final Class<?> clazz, final String name, final Class<?>... parameterTypes) throws NoSuchMethodException, SecurityException {
      return clazz.getMethod(this.mapMethodName(clazz, name, parameterTypes), parameterTypes);
   }

   @Override
   public MethodHandle findStatic(final Lookup lookup, final Class<?> refc, final String name, final MethodType type) throws NoSuchMethodException, IllegalAccessException {
      return lookup.findStatic(refc, this.mapMethodName(refc, name, type.parameterArray()), type);
   }

   @Override
   public MethodHandle findVirtual(final Lookup lookup, final Class<?> refc, final String name, final MethodType type) throws NoSuchMethodException, IllegalAccessException {
      return lookup.findVirtual(refc, this.mapMethodName(refc, name, type.parameterArray()), type);
   }

   @Override
   public Class<?> findClass(final Lookup lookup, final String targetName) throws ClassNotFoundException, IllegalAccessException {
      return lookup.findClass(this.mapClassOrArrayName(targetName));
   }

   @Override
   public MethodHandle findSpecial(final Lookup lookup, final Class<?> refc, final String name, final MethodType type, final Class<?> specialCaller) throws NoSuchMethodException, IllegalAccessException {
      return lookup.findSpecial(refc, this.mapMethodName(refc, name, type.parameterArray()), type, specialCaller);
   }

   @Override
   public MethodHandle findGetter(final Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
      return lookup.findGetter(refc, this.mapFieldName(refc, name), type);
   }

   @Override
   public MethodHandle findSetter(final Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
      return lookup.findSetter(refc, this.mapFieldName(refc, name), type);
   }

   @Override
   public MethodHandle findStaticGetter(final Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
      return lookup.findStaticGetter(refc, this.mapFieldName(refc, name), type);
   }

   @Override
   public MethodHandle findStaticSetter(final Lookup lookup, final Class<?> refc, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
      return lookup.findStaticSetter(refc, this.mapFieldName(refc, name), type);
   }

   @Override
   public MethodHandle bind(final Lookup lookup, final Object receiver, final String name, final MethodType type) throws NoSuchMethodException, IllegalAccessException {
      return lookup.bind(receiver, this.mapMethodName(receiver.getClass(), name, type.parameterArray()), type);
   }

   @Override
   public VarHandle findVarHandle(final Lookup lookup, final Class<?> recv, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
      return lookup.findVarHandle(recv, this.mapFieldName(recv, name), type);
   }

   @Override
   public VarHandle findStaticVarHandle(final Lookup lookup, final Class<?> decl, final String name, final Class<?> type) throws NoSuchFieldException, IllegalAccessException {
      return lookup.findStaticVarHandle(decl, this.mapFieldName(decl, name), type);
   }

   @Override
   public CallSite metafactory(
      final Lookup caller,
      final String interfaceMethodName,
      final MethodType factoryType,
      final MethodType interfaceMethodType,
      final MethodHandle implementation,
      final MethodType dynamicMethodType
   ) throws LambdaConversionException {
      return LambdaMetafactory.metafactory(
         caller,
         this.mapMethodName(factoryType.returnType(), interfaceMethodName, dynamicMethodType.parameterArray()),
         factoryType,
         interfaceMethodType,
         implementation,
         dynamicMethodType
      );
   }

   @Override
   public CallSite altMetafactory(final Lookup caller, final String interfaceMethodName, final MethodType factoryType, final Object... args) throws LambdaConversionException {
      if (args.length >= 3 && args[2] instanceof MethodType dynamicMethodType) {
         return LambdaMetafactory.altMetafactory(
            caller, this.mapMethodName(factoryType.returnType(), interfaceMethodName, dynamicMethodType.parameterArray()), factoryType, args
         );
      } else {
         throw new IllegalArgumentException("illegal or missing argument");
      }
   }

   @Override
   public Object getStaticFinal(final Lookup lookup, final String name, final Class<?> type, final Class<?> declaringClass) {
      return ConstantBootstraps.getStaticFinal(lookup, this.mapFieldName(declaringClass, name), type, declaringClass);
   }

   @Override
   public Object getStaticFinal(final Lookup lookup, final String name, final Class<?> type) {
      return ConstantBootstraps.getStaticFinal(lookup, this.mapFieldName(type, name), type);
   }

   @Override
   public VarHandle fieldVarHandle(final Lookup lookup, final String name, final Class<VarHandle> type, final Class<?> declaringClass, final Class<?> fieldType) {
      return ConstantBootstraps.fieldVarHandle(lookup, this.mapFieldName(declaringClass, name), type, declaringClass, fieldType);
   }

   @Override
   public VarHandle staticFieldVarHandle(
      final Lookup lookup, final String name, final Class<VarHandle> type, final Class<?> declaringClass, final Class<?> fieldType
   ) {
      return ConstantBootstraps.staticFieldVarHandle(lookup, this.mapFieldName(declaringClass, name), type, declaringClass, fieldType);
   }

   @Override
   public MethodType fromMethodDescriptorString(final String descriptor, final ClassLoader loader) throws IllegalArgumentException, TypeNotPresentException {
      if (descriptor.indexOf(76) == -1) {
         return MethodType.fromMethodDescriptorString(descriptor, loader);
      }

      StringBuilder desc = new StringBuilder(descriptor.length());
      int i = 0;
      int length = descriptor.length();

      while (i < length) {
         char c = descriptor.charAt(i);
         i++;
         desc.append(c);
         if (c == 'L') {
            int endIndex = descriptor.indexOf(59, i);
            if (endIndex == -1) {
               throw new IllegalArgumentException("'" + descriptor + "' is not a valid method descriptor.");
            }

            String unmappedSlash = descriptor.substring(i, endIndex);
            String unmappedDot = unmappedSlash.replace('/', '.');
            String mappedDot = this.mapClassName(unmappedDot);
            String result = mappedDot.equals(unmappedDot) ? unmappedSlash : mappedDot.replace('.', '/');
            i = endIndex;
            desc.append(result);
         }
      }

      return MethodType.fromMethodDescriptorString(desc.toString(), loader);
   }
}
