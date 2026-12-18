// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.reflectionrewriter.proxygenerator;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.io.InputStream;
import java.util.Objects;
import org.objectweb.asm.Type;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.FieldVisitor;
import java.util.Iterator;
import org.objectweb.asm.ClassWriter;
import java.util.Collection;
import java.util.HashSet;
import org.objectweb.asm.ClassVisitor;
import java.util.Set;
import org.objectweb.asm.ClassReader;

public final class ProxyGenerator
{
    private ProxyGenerator() {
    }
    
    public static byte[] generateProxy(final Class<?> proxyImplementation, final String generatedClassName) {
        final Set<Class<?>> parents = findParents(proxyImplementation);
        return generateProxy(classReader(proxyImplementation.getName()), generatedClassName, (ClassReader[])parents.stream().map(p -> classReader(p.getName())).toArray(ClassReader[]::new));
    }
    
    public static byte[] generateProxy(final ClassReader proxyImplementation, final String generatedClassName, final ClassReader... parents) {
        final DiscoverMethodsVisitor scanImpl = new DiscoverMethodsVisitor(589824, null);
        proxyImplementation.accept(scanImpl, 1);
        final Set<MethodInfo> methods = new HashSet<MethodInfo>(scanImpl.methods);
        final String proxy = scanImpl.name;
        for (final ClassReader parent : parents) {
            final DiscoverMethodsVisitor scanInterface = new DiscoverMethodsVisitor(589824, null);
            parent.accept(scanInterface, 1);
            methods.addAll(scanInterface.methods);
        }
        final ClassWriter classWriter = new ClassWriter(0);
        classWriter.visit(61, 49, generatedClassName, null, "java/lang/Object", null);
        instanceField(classWriter, proxy);
        constructor(classWriter);
        initMethod(classWriter, generatedClassName, proxy);
        for (final MethodInfo method : methods) {
            proxyMethod(classWriter, generatedClassName, proxy, method);
        }
        classWriter.visitEnd();
        return classWriter.toByteArray();
    }
    
    private static void instanceField(final ClassWriter classWriter, final String proxy) {
        final FieldVisitor fieldVisitor = classWriter.visitField(10, "INSTANCE", "L" + proxy, (String)null, (Object)null);
        fieldVisitor.visitEnd();
    }
    
    private static void constructor(final ClassWriter classWriter) {
        final MethodVisitor visitor = classWriter.visitMethod(2, "<init>", "()V", null, null);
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
        final MethodVisitor visitor = classWriter.visitMethod(9, "init", "(L" + proxy + ";)V", (String)null, (String[])null);
        visitor.visitCode();
        visitor.visitVarInsn(25, 0);
        visitor.visitFieldInsn(179, generatedClassName, "INSTANCE", "L" + proxy);
        visitor.visitInsn(177);
        visitor.visitMaxs(1, 1);
        visitor.visitEnd();
    }
    
    private static void proxyMethod(final ClassWriter classWriter, final String generatedClassName, final String proxy, final MethodInfo method) {
        final MethodVisitor visitor = classWriter.visitMethod(9, method.name, method.descriptor, method.signature, method.exceptions);
        visitor.visitCode();
        visitor.visitFieldInsn(178, generatedClassName, "INSTANCE", "L" + proxy);
        int stackSize = 1;
        final Type methodType = Type.getType(method.descriptor);
        int locals = 0;
        for (final Type argumentType : methodType.getArgumentTypes()) {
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
        final Set<Class<?>> ret = new HashSet<Class<?>>();
        findParents(ret, clazz);
        return ret;
    }
    
    private static void findParents(final Set<Class<?>> ret, final Class<?> clazz) {
        final Class<?> superClass = clazz.getSuperclass();
        if (superClass != null && superClass != Object.class) {
            ret.add(superClass);
            findParents(ret, superClass);
        }
        for (final Class<?> iface : clazz.getInterfaces()) {
            ret.add(iface);
            findParents(ret, iface);
        }
    }
    
    private static ClassReader classReader(final String className) {
        try (final InputStream is = ProxyGenerator.class.getClassLoader().getResourceAsStream(className.replace('.', '/') + ".class")) {
            Objects.requireNonNull(is, () -> "Class '" + className);
            return new ClassReader(is);
        }
        catch (final Exception ex) {
            throw new RuntimeException("Failed to read class '" + className, (Throwable)ex);
        }
    }
    
    record MethodInfo(String name, String descriptor, String signature, String[] exceptions) {
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            final MethodInfo that = (MethodInfo)o;
            return this.name.equals(that.name) && this.descriptor.equals(that.descriptor) && Objects.equals(this.signature, that.signature) && Arrays.equals(this.exceptions, that.exceptions);
        }
        
        @Override
        public int hashCode() {
            int result = Objects.hash(this.name, this.descriptor, this.signature);
            result = 31 * result + Arrays.hashCode(this.exceptions);
            return result;
        }
    }
    
    private static final class DiscoverMethodsVisitor extends ClassVisitor
    {
        private final List<MethodInfo> methods;
        private String name;
        
        DiscoverMethodsVisitor(final int api, final ClassVisitor visitor) {
            super(api, visitor);
            this.methods = new ArrayList<MethodInfo>();
        }
        
        @Override
        public void visit(final int version, final int access, final String name, final String signature, final String superName, final String[] interfaces) {
            super.visit(version, access, this.name = name, signature, superName, interfaces);
        }
        
        @Override
        public MethodVisitor visitMethod(final int access, final String name, final String descriptor, final String signature, final String[] exceptions) {
            if (!Modifier.isStatic(access) && Modifier.isPublic(access) && !name.equals("<init>")) {
                this.methods.add(new MethodInfo(name, descriptor, signature, exceptions));
            }
            return super.visitMethod(access, name, descriptor, signature, exceptions);
        }
    }
}
