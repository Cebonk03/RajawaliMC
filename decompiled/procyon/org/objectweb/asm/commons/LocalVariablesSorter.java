// 
// Decompiled by Procyon v0.6.0
// 

package org.objectweb.asm.commons;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.TypePath;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.MethodVisitor;

public class LocalVariablesSorter extends MethodVisitor
{
    private static final Type OBJECT_TYPE;
    private int[] remappedVariableIndices;
    private Object[] remappedLocalTypes;
    protected final int firstLocal;
    protected int nextLocal;
    
    public LocalVariablesSorter(final int access, final String descriptor, final MethodVisitor methodVisitor) {
        this(589824, access, descriptor, methodVisitor);
        if (this.getClass() != LocalVariablesSorter.class) {
            throw new IllegalStateException();
        }
    }
    
    protected LocalVariablesSorter(final int api, final int access, final String descriptor, final MethodVisitor methodVisitor) {
        super(api, methodVisitor);
        this.remappedVariableIndices = new int[40];
        this.remappedLocalTypes = new Object[20];
        this.nextLocal = (((0x8 & access) == 0x0) ? 1 : 0);
        for (final Type argumentType : Type.getArgumentTypes(descriptor)) {
            this.nextLocal += argumentType.getSize();
        }
        this.firstLocal = this.nextLocal;
    }
    
    @Override
    public void visitVarInsn(final int opcode, final int varIndex) {
        Type varType = null;
        switch (opcode) {
            case 22:
            case 55: {
                varType = Type.LONG_TYPE;
                break;
            }
            case 24:
            case 57: {
                varType = Type.DOUBLE_TYPE;
                break;
            }
            case 23:
            case 56: {
                varType = Type.FLOAT_TYPE;
                break;
            }
            case 21:
            case 54: {
                varType = Type.INT_TYPE;
                break;
            }
            case 25:
            case 58:
            case 169: {
                varType = LocalVariablesSorter.OBJECT_TYPE;
                break;
            }
            default: {
                throw new IllegalArgumentException(stringConcat$0(opcode));
            }
        }
        super.visitVarInsn(opcode, this.remap(varIndex, varType));
    }
    
    private static /* synthetic */ String stringConcat$0(final int i) {
        return "Invalid opcode " + i;
    }
    
    @Override
    public void visitIincInsn(final int varIndex, final int increment) {
        super.visitIincInsn(this.remap(varIndex, Type.INT_TYPE), increment);
    }
    
    @Override
    public void visitMaxs(final int maxStack, final int maxLocals) {
        super.visitMaxs(maxStack, this.nextLocal);
    }
    
    @Override
    public void visitLocalVariable(final String name, final String descriptor, final String signature, final Label start, final Label end, final int index) {
        final int remappedIndex = this.remap(index, Type.getType(descriptor));
        super.visitLocalVariable(name, descriptor, signature, start, end, remappedIndex);
    }
    
    @Override
    public AnnotationVisitor visitLocalVariableAnnotation(final int typeRef, final TypePath typePath, final Label[] start, final Label[] end, final int[] index, final String descriptor, final boolean visible) {
        final Type type = Type.getType(descriptor);
        final int[] remappedIndex = new int[index.length];
        for (int i = 0; i < remappedIndex.length; ++i) {
            remappedIndex[i] = this.remap(index[i], type);
        }
        return super.visitLocalVariableAnnotation(typeRef, typePath, start, end, remappedIndex, descriptor, visible);
    }
    
    @Override
    public void visitFrame(final int type, final int numLocal, final Object[] local, final int numStack, final Object[] stack) {
        if (type != -1) {
            throw new IllegalArgumentException("LocalVariablesSorter only accepts expanded frames (see ClassReader.EXPAND_FRAMES)");
        }
        final Object[] oldRemappedLocals = new Object[this.remappedLocalTypes.length];
        System.arraycopy(this.remappedLocalTypes, 0, oldRemappedLocals, 0, oldRemappedLocals.length);
        this.updateNewLocals(this.remappedLocalTypes);
        int oldVar = 0;
        for (final Object localType : local) {
            if (localType != Opcodes.TOP) {
                Type varType = LocalVariablesSorter.OBJECT_TYPE;
                if (localType == Opcodes.INTEGER) {
                    varType = Type.INT_TYPE;
                }
                else if (localType == Opcodes.FLOAT) {
                    varType = Type.FLOAT_TYPE;
                }
                else if (localType == Opcodes.LONG) {
                    varType = Type.LONG_TYPE;
                }
                else if (localType == Opcodes.DOUBLE) {
                    varType = Type.DOUBLE_TYPE;
                }
                else if (localType instanceof String) {
                    varType = Type.getObjectType((String)localType);
                }
                this.setFrameLocal(this.remap(oldVar, varType), localType);
            }
            oldVar += ((localType == Opcodes.LONG || localType == Opcodes.DOUBLE) ? 2 : 1);
        }
        oldVar = 0;
        int newVar = 0;
        int remappedNumLocal = 0;
        while (oldVar < this.remappedLocalTypes.length) {
            final Object localType2 = this.remappedLocalTypes[oldVar];
            oldVar += ((localType2 == Opcodes.LONG || localType2 == Opcodes.DOUBLE) ? 2 : 1);
            if (localType2 != null && localType2 != Opcodes.TOP) {
                this.remappedLocalTypes[newVar++] = localType2;
                remappedNumLocal = newVar;
            }
            else {
                this.remappedLocalTypes[newVar++] = Opcodes.TOP;
            }
        }
        super.visitFrame(type, remappedNumLocal, this.remappedLocalTypes, numStack, stack);
        this.remappedLocalTypes = oldRemappedLocals;
    }
    
    public int newLocal(final Type type) {
        Object localType = null;
        switch (type.getSort()) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 5: {
                localType = Opcodes.INTEGER;
                break;
            }
            case 6: {
                localType = Opcodes.FLOAT;
                break;
            }
            case 7: {
                localType = Opcodes.LONG;
                break;
            }
            case 8: {
                localType = Opcodes.DOUBLE;
                break;
            }
            case 9: {
                localType = type.getDescriptor();
                break;
            }
            case 10: {
                localType = type.getInternalName();
                break;
            }
            default: {
                throw new AssertionError();
            }
        }
        final int local = this.newLocalMapping(type);
        this.setLocalType(local, type);
        this.setFrameLocal(local, localType);
        return local;
    }
    
    protected void updateNewLocals(final Object[] newLocals) {
    }
    
    protected void setLocalType(final int local, final Type type) {
    }
    
    private void setFrameLocal(final int local, final Object type) {
        final int numLocals = this.remappedLocalTypes.length;
        if (local >= numLocals) {
            final Object[] newRemappedLocalTypes = new Object[Math.max(2 * numLocals, local + 1)];
            System.arraycopy(this.remappedLocalTypes, 0, newRemappedLocalTypes, 0, numLocals);
            this.remappedLocalTypes = newRemappedLocalTypes;
        }
        this.remappedLocalTypes[local] = type;
    }
    
    private int remap(final int varIndex, final Type type) {
        if (varIndex + type.getSize() <= this.firstLocal) {
            return varIndex;
        }
        final int key = 2 * varIndex + type.getSize() - 1;
        final int size = this.remappedVariableIndices.length;
        if (key >= size) {
            final int[] newRemappedVariableIndices = new int[Math.max(2 * size, key + 1)];
            System.arraycopy(this.remappedVariableIndices, 0, newRemappedVariableIndices, 0, size);
            this.remappedVariableIndices = newRemappedVariableIndices;
        }
        int value = this.remappedVariableIndices[key];
        if (value == 0) {
            value = this.newLocalMapping(type);
            this.setLocalType(value, type);
            this.remappedVariableIndices[key] = value + 1;
        }
        else {
            --value;
        }
        return value;
    }
    
    protected int newLocalMapping(final Type type) {
        final int local = this.nextLocal;
        this.nextLocal += type.getSize();
        return local;
    }
    
    static {
        OBJECT_TYPE = Type.getObjectType("java/lang/Object");
    }
}
