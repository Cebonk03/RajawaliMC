/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.internal;

import java.util.ArrayList;
import net.neoforged.art.internal.EnhancedRemapper;
import net.neoforged.art.internal.RenamingTransformer;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.MethodRemapper;

class EnhancedClassRemapper
extends ClassRemapper {
    private final EnhancedRemapper remapper;
    private final RenamingTransformer transformer;
    private static final Handle META_FACTORY = new Handle(6, "java/lang/invoke/LambdaMetafactory", "metafactory", "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;", false);
    private static final Handle ALT_META_FACTORY = new Handle(6, "java/lang/invoke/LambdaMetafactory", "altMetafactory", "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite;", false);
    private static transient /* synthetic */ String eDabOzwcwi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    EnhancedClassRemapper(ClassVisitor classVisitor, EnhancedRemapper remapper, RenamingTransformer transformer) {
        super(classVisitor, remapper);
        this.remapper = remapper;
        this.transformer = transformer;
    }

    @Override
    public MethodVisitor visitMethod(int access, final String mname, final String mdescriptor, String msignature, String[] exceptions) {
        String remappedDescriptor = this.remapper.mapMethodDesc(mdescriptor);
        MethodVisitor methodVisitor = this.cv.visitMethod(access, this.remapper.mapMethodName(this.className, mname, mdescriptor), remappedDescriptor, this.remapper.mapSignature(msignature, false), exceptions == null ? null : this.remapper.mapTypes(exceptions));
        if (methodVisitor == null) {
            return null;
        }
        if ((access & 0x500) != 0) {
            this.renameAbstract(access, mname, mdescriptor);
        }
        return new MethodRemapper(methodVisitor, this.remapper){
            private static transient /* synthetic */ String ZQHanJqePL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public void visitLocalVariable(String pname, String pdescriptor, String psignature, Label start, Label end, int index) {
                super.visitLocalVariable(EnhancedClassRemapper.this.remapper.mapParameterName(EnhancedClassRemapper.this.className, mname, mdescriptor, index, pname), pdescriptor, psignature, start, end, index);
            }

            @Override
            public void visitInvokeDynamicInsn(String name, String descriptor, Handle bootstrapMethodHandle, Object ... bootstrapMethodArguments) {
                if (META_FACTORY.equals(bootstrapMethodHandle) || ALT_META_FACTORY.equals(bootstrapMethodHandle)) {
                    String owner = Type.getReturnType(descriptor).getInternalName();
                    String odesc = ((Type)bootstrapMethodArguments[0]).getDescriptor();
                    Object[] remappedBootstrapMethodArguments = new Object[bootstrapMethodArguments.length];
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

    private void renameAbstract(int access, String name, String descriptor) {
        Type[] types = Type.getArgumentTypes(descriptor);
        if (types.length == 0) {
            return;
        }
        ArrayList<String> names = new ArrayList<String>();
        int i = (access & 8) == 0 ? 1 : 0;
        for (Type type : types) {
            names.add(this.remapper.mapParameterName(this.className, name, descriptor, i, "var" + i));
            i += type.getSize();
        }
        this.transformer.storeNames(this.remapper.mapType(this.className), this.remapper.mapMethodName(this.className, name, descriptor), this.remapper.mapMethodDesc(descriptor), names);
    }
}

