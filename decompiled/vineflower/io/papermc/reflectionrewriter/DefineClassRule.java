package io.papermc.reflectionrewriter;

import io.papermc.asm.ClassInfo;
import io.papermc.asm.ClassInfoProvider;
import io.papermc.asm.ClassProcessingContext;
import io.papermc.asm.rules.RewriteRule;
import io.papermc.asm.rules.method.MethodRewriteRule;
import io.papermc.asm.util.DescriptorUtils;
import io.papermc.asm.util.OpcodeUtils;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.util.Set;

public final class DefineClassRule implements MethodRewriteRule {
   private static final Set<String> CLASS_LOADER_DESCS = Set.of(
      "([BII)Ljava/lang/Class;",
      "(Ljava/lang/String;[BII)Ljava/lang/Class;",
      "(Ljava/lang/String;[BIILjava/security/ProtectionDomain;)Ljava/lang/Class;",
      "(Ljava/lang/String;Ljava/nio/ByteBuffer;Ljava/security/ProtectionDomain;)Ljava/lang/Class;"
   );
   private static final Set<String> SECURE_CLASS_LOADER_DESCS = Set.of(
      "(Ljava/lang/String;Ljava/nio/ByteBuffer;Ljava/security/CodeSource;)Ljava/lang/Class;",
      "(Ljava/lang/String;[BIILjava/security/CodeSource;)Ljava/lang/Class;"
   );
   private final ClassDesc proxy;
   private final boolean assumeClassLoader;

   private DefineClassRule(final String proxyClassName, final boolean assumeClassLoader) {
      this.proxy = DescriptorUtils.fromOwner(proxyClassName);
      this.assumeClassLoader = assumeClassLoader;
   }

   @Override
   public MethodRewriteRule.Rewrite<?> rewrite(
      final ClassProcessingContext context,
      final boolean isInvokeDynamic,
      final int opcode,
      final ClassDesc ownerDesc,
      final String name,
      MethodTypeDesc descriptor,
      final boolean isInterface
   ) {
      String owner = DescriptorUtils.toOwner(ownerDesc);
      if (name.equals("defineClass") && !OpcodeUtils.isStatic(opcode, isInvokeDynamic)) {
         if (owner.equals("java/lang/invoke/MethodHandles$Lookup") && descriptor.descriptorString().equals("([B)Ljava/lang/Class;")) {
            descriptor = descriptor.insertParameterTypes(0, DescriptorUtils.fromOwner("java/lang/invoke/MethodHandles$Lookup"));
            new MethodRewriteRule.RewriteSingle(OpcodeUtils.staticOp(isInvokeDynamic), this.proxy, name, descriptor, false, isInvokeDynamic);
         }

         String superName = context.processingClassSuperClassName();
         if (superName != null) {
            if (CLASS_LOADER_DESCS.contains(descriptor.descriptorString())
               && this.isClassLoader(context.classInfoProvider(), superName)
               && (owner.equals(context.processingClassName()) || this.isClassLoader(context.classInfoProvider(), owner))) {
               return this.classLoaderRewrite(isInvokeDynamic, name, descriptor);
            }

            if (SECURE_CLASS_LOADER_DESCS.contains(descriptor.descriptorString())
               && this.isSecureClassLoader(context.classInfoProvider(), superName)
               && (owner.equals(context.processingClassName()) || this.isSecureClassLoader(context.classInfoProvider(), owner))) {
               return this.classLoaderRewrite(isInvokeDynamic, name, descriptor);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private MethodRewriteRule.Rewrite<?> classLoaderRewrite(final boolean isInvokeDynamic, final String name, MethodTypeDesc descriptor) {
      descriptor = descriptor.insertParameterTypes(0, DescriptorUtils.fromOwner("java/lang/Object"));
      return new MethodRewriteRule.RewriteSingle(OpcodeUtils.staticOp(isInvokeDynamic), this.proxy, name, descriptor, false, isInvokeDynamic);
   }

   private boolean isSecureClassLoader(final ClassInfoProvider classInfoProvider, final String className) {
      return is(classInfoProvider, className, "java/security/SecureClassLoader", this.assumeClassLoader);
   }

   private boolean isClassLoader(final ClassInfoProvider classInfoProvider, final String className) {
      return is(classInfoProvider, className, "java/lang/ClassLoader", this.assumeClassLoader);
   }

   public static RewriteRule create(final String proxyClassName) {
      return create(proxyClassName, false);
   }

   public static RewriteRule create(final String proxyClassName, final boolean assumeClassLoader) {
      return new DefineClassRule(proxyClassName, assumeClassLoader);
   }

   private static boolean is(final ClassInfoProvider classInfoProvider, final String className, final String checkForName, final boolean assumeClassLoader) {
      if (className.equals(checkForName)) {
         return true;
      } else {
         ClassInfo info = classInfoProvider.info(className);
         if (info != null) {
            String superName = info.superClassName();
            return superName != null ? is(classInfoProvider, superName, checkForName, assumeClassLoader) : false;
         } else {
            return assumeClassLoader;
         }
      }
   }
}
