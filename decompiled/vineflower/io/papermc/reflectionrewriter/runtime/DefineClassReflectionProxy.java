package io.papermc.reflectionrewriter.runtime;

import java.lang.invoke.MethodHandles.Lookup;
import java.nio.ByteBuffer;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.util.function.Function;

public interface DefineClassReflectionProxy {
   Class<?> defineClass(Object loader, byte[] b, int off, int len) throws ClassFormatError;

   Class<?> defineClass(Object loader, String name, byte[] b, int off, int len) throws ClassFormatError;

   Class<?> defineClass(Object loader, String name, byte[] b, int off, int len, ProtectionDomain protectionDomain) throws ClassFormatError;

   Class<?> defineClass(Object loader, String name, ByteBuffer b, ProtectionDomain protectionDomain) throws ClassFormatError;

   Class<?> defineClass(Object secureLoader, String name, byte[] b, int off, int len, CodeSource cs);

   Class<?> defineClass(Object secureLoader, String name, ByteBuffer b, CodeSource cs);

   Class<?> defineClass(Lookup lookup, byte[] bytes) throws IllegalAccessException;

   static DefineClassReflectionProxy create(final Function<byte[], byte[]> classTransformer) {
      return new DefineClassReflectionProxyImpl(classTransformer);
   }
}
