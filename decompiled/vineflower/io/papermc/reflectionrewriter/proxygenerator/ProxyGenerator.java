package io.papermc.reflectionrewriter.proxygenerator;

import java.io.InputStream;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;

public final class ProxyGenerator {
   private ProxyGenerator() {
   }

   public static byte[] generateProxy(final Class<?> proxyImplementation, final String generatedClassName) {
      Set<Class<?>> parents = findParents(proxyImplementation);
      return generateProxy(
         classReader(proxyImplementation.getName()), generatedClassName, parents.stream().map(p -> classReader(p.getName())).toArray(ClassReader[]::new)
      );
   }

   public static byte[] generateProxy(final ClassReader proxyImplementation, final String generatedClassName, final ClassReader... parents) {
      ProxyGenerator.DiscoverMethodsVisitor scanImpl = new ProxyGenerator.DiscoverMethodsVisitor(589824, null);
      proxyImplementation.accept(scanImpl, 1);
      Set<ProxyGenerator.MethodInfo> methods = new HashSet<>(scanImpl.methods);
      String proxy = scanImpl.name;

      for (ClassReader parent : parents) {
         ProxyGenerator.DiscoverMethodsVisitor scanInterface = new ProxyGenerator.DiscoverMethodsVisitor(589824, null);
         parent.accept(scanInterface, 1);
         methods.addAll(scanInterface.methods);
      }

      ClassWriter classWriter = new ClassWriter(0);
      classWriter.visit(61, 49, generatedClassName, null, "java/lang/Object", null);
      instanceField(classWriter, proxy);
      constructor(classWriter);
      initMethod(classWriter, generatedClassName, proxy);

      for (ProxyGenerator.MethodInfo method : methods) {
         proxyMethod(classWriter, generatedClassName, proxy, method);
      }

      classWriter.visitEnd();
      return classWriter.toByteArray();
   }

   private static void instanceField(final ClassWriter classWriter, final String proxy) {
      FieldVisitor fieldVisitor = classWriter.visitField(10, "INSTANCE", "L" + proxy + ";", null, null);
      fieldVisitor.visitEnd();
   }

   private static void constructor(final ClassWriter classWriter) {
      MethodVisitor visitor = classWriter.visitMethod(2, "<init>", "()V", null, null);
      visitor.visitCode();
      visitor.visitVarInsn(25, 0);
      visitor.visitMethodInsn(183, "java/lang/Object", "<init>", "()V", false);
      visitor.visitTypeInsn(187, "java/lang/IllegalStateException");
      visitor.visitInsn(89);
      visitor.visitMethodInsn(183, "java/lang/IllegalStateException", "<init>", "()V", false);
      visitor.visitInsn(191);
      visitor.visitMaxs(2, 1);
      visitor.visitEnd();
   }

   private static void initMethod(final ClassWriter classWriter, final String generatedClassName, final String proxy) {
      MethodVisitor visitor = classWriter.visitMethod(9, "init", "(L" + proxy + ";)V", null, null);
      visitor.visitCode();
      visitor.visitVarInsn(25, 0);
      visitor.visitFieldInsn(179, generatedClassName, "INSTANCE", "L" + proxy + ";");
      visitor.visitInsn(177);
      visitor.visitMaxs(1, 1);
      visitor.visitEnd();
   }

   private static void proxyMethod(final ClassWriter classWriter, final String generatedClassName, final String proxy, final ProxyGenerator.MethodInfo method) {
      MethodVisitor visitor = classWriter.visitMethod(9, method.name, method.descriptor, method.signature, method.exceptions);
      visitor.visitCode();
      visitor.visitFieldInsn(178, generatedClassName, "INSTANCE", "L" + proxy + ";");
      int stackSize = 1;
      Type methodType = Type.getType(method.descriptor);
      int locals = 0;

      for (Type argumentType : methodType.getArgumentTypes()) {
         visitor.visitVarInsn(argumentType.getOpcode(21), locals);
         locals += argumentType.getSize();
      }

      stackSize += locals;
      visitor.visitMethodInsn(182, proxy, method.name, method.descriptor, false);
      visitor.visitInsn(methodType.getReturnType().getOpcode(172));
      stackSize += methodType.getReturnType().getSize();
      visitor.visitMaxs(stackSize, locals);
      visitor.visitEnd();
   }

   private static Set<Class<?>> findParents(final Class<?> clazz) {
      Set<Class<?>> ret = new HashSet<>();
      findParents(ret, clazz);
      return ret;
   }

   private static void findParents(final Set<Class<?>> ret, final Class<?> clazz) {
      Class<?> superClass = clazz.getSuperclass();
      if (superClass != null && superClass != Object.class) {
         ret.add(superClass);
         findParents(ret, superClass);
      }

      for (Class<?> iface : clazz.getInterfaces()) {
         ret.add(iface);
         findParents(ret, iface);
      }
   }

   private static ClassReader classReader(final String className) {
      try (InputStream is = ProxyGenerator.class.getClassLoader().getResourceAsStream(className.replace('.', '/') + ".class")) {
         Objects.requireNonNull(is, () -> "Class '" + className + "'");
         return new ClassReader(is);
      } catch (Exception ex) {
         throw new RuntimeException("Failed to read class '" + className + "'", ex);
      }
   }

   private static final class DiscoverMethodsVisitor extends ClassVisitor {
      private final List<ProxyGenerator.MethodInfo> methods = new ArrayList<>();
      private @MonotonicNonNull String name;

      DiscoverMethodsVisitor(final int api, final @Nullable ClassVisitor visitor) {
         super(api, visitor);
      }

      @Override
      public void visit(final int version, final int access, final String name, final String signature, final String superName, final String[] interfaces) {
         this.name = name;
         super.visit(version, access, name, signature, superName, interfaces);
      }

      @Override
      public MethodVisitor visitMethod(final int access, final String name, final String descriptor, final String signature, final String[] exceptions) {
         if (!Modifier.isStatic(access) && Modifier.isPublic(access) && !name.equals("<init>")) {
            this.methods.add(new ProxyGenerator.MethodInfo(name, descriptor, signature, exceptions));
         }

         return super.visitMethod(access, name, descriptor, signature, exceptions);
      }
   }

   private record MethodInfo(String name, String descriptor, @Nullable String signature, String @Nullable [] exceptions) {
      @Override
      public boolean equals(final @Nullable Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            ProxyGenerator.MethodInfo that = (ProxyGenerator.MethodInfo)o;
            return this.name.equals(that.name)
               && this.descriptor.equals(that.descriptor)
               && Objects.equals(this.signature, that.signature)
               && Arrays.equals(this.exceptions, that.exceptions);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         int result = Objects.hash(this.name, this.descriptor, this.signature);
         return 31 * result + Arrays.hashCode(this.exceptions);
      }
   }
}
