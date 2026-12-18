package io.papermc.reflectionrewriter.runtime;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.nio.ByteBuffer;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.security.SecureClassLoader;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;

final class DefineClassReflectionProxyImpl implements DefineClassReflectionProxy {
   private static final Lookup LOOKUP = MethodHandles.lookup();
   private final Map<DefineClassReflectionProxyImpl.MethodKey, MethodHandle> handles = new ConcurrentHashMap<>();
   private final Function<byte[], byte[]> classTransformer;

   DefineClassReflectionProxyImpl(final Function<byte[], byte[]> classTransformer) {
      this.classTransformer = classTransformer;
   }

   @Override
   public Class<?> defineClass(final Object loader, final byte[] b, final int off, final int len) throws ClassFormatError {
      try {
         MethodHandle handle = this.defineClassHandle(loader.getClass(), MethodType.methodType(Class.class, byte[].class, int.class, int.class));
         if (!(loader instanceof ClassLoader)) {
            return (Class)handle.invokeExact((Object)loader, (byte[])b, (int)off, (int)len);
         }

         byte[] bytes = slice(b, off, len);
         byte[] transformed = this.classTransformer.apply(bytes);
         return (Class)handle.invokeExact((Object)loader, (byte[])transformed, (int)0, (int)transformed.length);
      } catch (Throwable ex) {
         throw (RuntimeException)sneakyThrow(ex);
      }
   }

   @Override
   public Class<?> defineClass(final Object loader, final String name, final byte[] b, final int off, final int len) throws ClassFormatError {
      try {
         MethodHandle handle = this.defineClassHandle(loader.getClass(), MethodType.methodType(Class.class, String.class, byte[].class, int.class, int.class));
         if (!(loader instanceof ClassLoader)) {
            return (Class)handle.invokeExact((Object)loader, (String)name, (byte[])b, (int)off, (int)len);
         }

         byte[] bytes = slice(b, off, len);
         byte[] transformed = this.classTransformer.apply(bytes);
         return (Class)handle.invokeExact((Object)loader, (String)name, (byte[])transformed, (int)0, (int)transformed.length);
      } catch (Throwable ex) {
         throw (RuntimeException)sneakyThrow(ex);
      }
   }

   @Override
   public Class<?> defineClass(
      final Object loader, final @Nullable String name, final byte[] b, final int off, final int len, final @Nullable ProtectionDomain protectionDomain
   ) throws ClassFormatError {
      try {
         MethodHandle handle = this.defineClassHandle(
            loader.getClass(), MethodType.methodType(Class.class, String.class, byte[].class, int.class, int.class, ProtectionDomain.class)
         );
         if (!(loader instanceof ClassLoader)) {
            return (Class)handle.invokeExact((Object)loader, (String)name, (byte[])b, (int)off, (int)len, (ProtectionDomain)protectionDomain);
         }

         byte[] bytes = slice(b, off, len);
         byte[] transformed = this.classTransformer.apply(bytes);
         return (Class)handle.invokeExact(
            (Object)loader, (String)name, (byte[])transformed, (int)0, (int)transformed.length, (ProtectionDomain)protectionDomain
         );
      } catch (Throwable ex) {
         throw (RuntimeException)sneakyThrow(ex);
      }
   }

   @Override
   public Class<?> defineClass(final Object loader, final String name, final ByteBuffer b, final ProtectionDomain protectionDomain) throws ClassFormatError {
      try {
         MethodHandle handle = this.defineClassHandle(
            loader.getClass(), MethodType.methodType(Class.class, String.class, ByteBuffer.class, ProtectionDomain.class)
         );
         if (!(loader instanceof ClassLoader)) {
            return (Class)handle.invokeExact((Object)loader, (String)name, (ByteBuffer)b, (ProtectionDomain)protectionDomain);
         }

         byte[] bytes = slice(b);
         byte[] transformed = this.classTransformer.apply(bytes);
         return (Class)handle.invokeExact((Object)loader, (String)name, (ByteBuffer)ByteBuffer.wrap(transformed), (ProtectionDomain)protectionDomain);
      } catch (Throwable ex) {
         throw (RuntimeException)sneakyThrow(ex);
      }
   }

   @Override
   public Class<?> defineClass(final Object secureLoader, final String name, final byte[] b, final int off, final int len, final CodeSource cs) {
      try {
         MethodHandle handle = this.defineClassHandle(
            secureLoader.getClass(), MethodType.methodType(Class.class, String.class, byte[].class, int.class, int.class, CodeSource.class)
         );
         if (!(secureLoader instanceof SecureClassLoader)) {
            return (Class)handle.invokeExact((Object)secureLoader, (String)name, (byte[])b, (int)off, (int)len, (CodeSource)cs);
         }

         byte[] bytes = slice(b, off, len);
         byte[] transformed = this.classTransformer.apply(bytes);
         return (Class)handle.invokeExact((Object)secureLoader, (String)name, (byte[])transformed, (int)0, (int)transformed.length, (CodeSource)cs);
      } catch (Throwable ex) {
         throw (RuntimeException)sneakyThrow(ex);
      }
   }

   @Override
   public Class<?> defineClass(final Object secureLoader, final String name, final ByteBuffer b, final CodeSource cs) {
      try {
         MethodHandle handle = this.defineClassHandle(
            secureLoader.getClass(), MethodType.methodType(Class.class, String.class, ByteBuffer.class, CodeSource.class)
         );
         if (!(secureLoader instanceof SecureClassLoader)) {
            return (Class)handle.invokeExact((Object)secureLoader, (String)name, (ByteBuffer)b, (CodeSource)cs);
         }

         byte[] bytes = slice(b);
         byte[] transformed = this.classTransformer.apply(bytes);
         return (Class)handle.invokeExact((Object)secureLoader, (String)name, (ByteBuffer)ByteBuffer.wrap(transformed), (CodeSource)cs);
      } catch (Throwable ex) {
         throw (RuntimeException)sneakyThrow(ex);
      }
   }

   @Override
   public Class<?> defineClass(final Lookup lookup, final byte[] bytes) throws IllegalAccessException {
      return lookup.defineClass(this.classTransformer.apply(bytes));
   }

   private MethodHandle defineClassHandle(final Class<?> loaderType, final MethodType methodType) {
      return this.handles
         .computeIfAbsent(
            new DefineClassReflectionProxyImpl.MethodKey(loaderType, methodType),
            methodKey -> {
               try {
                  return MethodHandles.privateLookupIn(methodKey.owner(), LOOKUP)
                     .findVirtual(methodKey.owner(), "defineClass", methodKey.methodType())
                     .asType(methodKey.methodType().insertParameterTypes(0, Object.class));
               } catch (ReflectiveOperationException ex) {
                  throw new RuntimeException("Failed to lookup defineClass handle", ex);
               }
            }
         );
   }

   private static byte[] slice(final byte[] bytes, final int start, final int len) {
      byte[] ret = new byte[len];
      System.arraycopy(bytes, start, ret, 0, len);
      return ret;
   }

   private static byte[] slice(final ByteBuffer b) {
      int len = b.remaining();
      byte[] tb = new byte[len];
      if (b.hasArray()) {
         System.arraycopy(b.array(), b.position() + b.arrayOffset(), tb, 0, len);
      } else {
         b.get(tb);
      }

      return tb;
   }

   private static <X extends Throwable> X sneakyThrow(final Throwable ex) throws X {
      throw ex;
   }

   private record MethodKey(Class<?> owner, MethodType methodType) {
   }
}
