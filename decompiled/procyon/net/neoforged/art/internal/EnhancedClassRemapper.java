// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import java.util.List;
import java.util.Collection;
import java.util.ArrayList;
import org.objectweb.asm.Type;
import org.objectweb.asm.Label;
import org.objectweb.asm.commons.MethodRemapper;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.commons.ClassRemapper;

class EnhancedClassRemapper extends ClassRemapper
{
    private final EnhancedRemapper remapper;
    private final RenamingTransformer transformer;
    private static final Handle META_FACTORY;
    private static final Handle ALT_META_FACTORY;
    
    EnhancedClassRemapper(final ClassVisitor classVisitor, final EnhancedRemapper remapper, final RenamingTransformer transformer) {
        super(classVisitor, remapper);
        this.remapper = remapper;
        this.transformer = transformer;
    }
    
    @Override
    public MethodVisitor visitMethod(final int access, final String mname, final String mdescriptor, final String msignature, final String[] exceptions) {
        final String remappedDescriptor = this.remapper.mapMethodDesc(mdescriptor);
        final MethodVisitor methodVisitor = this.cv.visitMethod(access, this.remapper.mapMethodName(this.className, mname, mdescriptor), remappedDescriptor, this.remapper.mapSignature(msignature, false), (String[])((exceptions == null) ? null : this.remapper.mapTypes(exceptions)));
        if (methodVisitor == null) {
            return null;
        }
        if ((access & 0x500) != 0x0) {
            this.renameAbstract(access, mname, mdescriptor);
        }
        return new MethodRemapper(methodVisitor, this.remapper) {
            @Override
            public void visitLocalVariable(final String pname, final String pdescriptor, final String psignature, final Label start, final Label end, final int index) {
                super.visitLocalVariable(EnhancedClassRemapper.this.remapper.mapParameterName(EnhancedClassRemapper.this.className, mname, mdescriptor, index, pname), pdescriptor, psignature, start, end, index);
            }
            
            @Override
            public void visitInvokeDynamicInsn(final String name, final String descriptor, final Handle bootstrapMethodHandle, final Object... bootstrapMethodArguments) {
                if (EnhancedClassRemapper.META_FACTORY.equals(bootstrapMethodHandle) || EnhancedClassRemapper.ALT_META_FACTORY.equals(bootstrapMethodHandle)) {
                    final String owner = Type.getReturnType(descriptor).getInternalName();
                    final String odesc = ((Type)bootstrapMethodArguments[0]).getDescriptor();
                    final Object[] remappedBootstrapMethodArguments = new Object[bootstrapMethodArguments.length];
                    for (int i = 0; i < bootstrapMethodArguments.length; ++i) {
                        remappedBootstrapMethodArguments[i] = this.remapper.mapValue(bootstrapMethodArguments[i]);
                    }
                    this.mv.visitInvokeDynamicInsn(this.remapper.mapMethodName(owner, name, odesc), this.remapper.mapMethodDesc(descriptor), (Handle)this.remapper.mapValue(bootstrapMethodHandle), remappedBootstrapMethodArguments);
                    return;
                }
                super.visitInvokeDynamicInsn(name, descriptor, bootstrapMethodHandle, bootstrapMethodArguments);
            }
        };
    }
    
    private void renameAbstract(final int access, final String name, final String descriptor) {
        final Type[] types = Type.getArgumentTypes(descriptor);
        if (types.length == 0) {
            return;
        }
        final List<String> names = new ArrayList<String>();
        int i = ((access & 0x8) == 0x0) ? 1 : 0;
        for (final Type type : types) {
            names.add(this.remapper.mapParameterName(this.className, name, descriptor, i, "var" + i));
            i += type.getSize();
        }
        this.transformer.storeNames(this.remapper.mapType(this.className), this.remapper.mapMethodName(this.className, name, descriptor), this.remapper.mapMethodDesc(descriptor), names);
    }
    
    static {
        META_FACTORY = new Handle(6, "java/lang/invoke/LambdaMetafactory", "metafactory", "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;", false);
        ALT_META_FACTORY = new Handle(6, "java/lang/invoke/LambdaMetafactory", "altMetafactory", "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite;", false);
    }
}
