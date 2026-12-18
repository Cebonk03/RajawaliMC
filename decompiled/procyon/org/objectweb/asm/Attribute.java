// 
// Decompiled by Procyon v0.6.0
// 

package org.objectweb.asm;

public class Attribute
{
    public final String type;
    private ByteVector cachedContent;
    Attribute nextAttribute;
    
    protected Attribute(final String type) {
        this.type = type;
    }
    
    public boolean isUnknown() {
        return true;
    }
    
    public boolean isCodeAttribute() {
        return false;
    }
    
    @Deprecated
    protected Label[] getLabels() {
        return new Label[0];
    }
    
    protected Attribute read(final ClassReader classReader, final int offset, final int length, final char[] charBuffer, final int codeAttributeOffset, final Label[] labels) {
        final Attribute attribute = new Attribute(this.type);
        attribute.cachedContent = new ByteVector(classReader.readBytes(offset, length));
        return attribute;
    }
    
    public static Attribute read(final Attribute attribute, final ClassReader classReader, final int offset, final int length, final char[] charBuffer, final int codeAttributeOffset, final Label[] labels) {
        return attribute.read(classReader, offset, length, charBuffer, codeAttributeOffset, labels);
    }
    
    public static Label readLabel(final ClassReader classReader, final int bytecodeOffset, final Label[] labels) {
        return classReader.readLabel(bytecodeOffset, labels);
    }
    
    private ByteVector maybeWrite(final ClassWriter classWriter, final byte[] code, final int codeLength, final int maxStack, final int maxLocals) {
        if (this.cachedContent == null) {
            this.cachedContent = this.write(classWriter, code, codeLength, maxStack, maxLocals);
        }
        return this.cachedContent;
    }
    
    protected ByteVector write(final ClassWriter classWriter, final byte[] code, final int codeLength, final int maxStack, final int maxLocals) {
        return this.cachedContent;
    }
    
    public static byte[] write(final Attribute attribute, final ClassWriter classWriter, final byte[] code, final int codeLength, final int maxStack, final int maxLocals) {
        final ByteVector content = attribute.maybeWrite(classWriter, code, codeLength, maxStack, maxLocals);
        final byte[] result = new byte[content.length];
        System.arraycopy(content.data, 0, result, 0, content.length);
        return result;
    }
    
    final int getAttributeCount() {
        int count = 0;
        for (Attribute attribute = this; attribute != null; attribute = attribute.nextAttribute) {
            ++count;
        }
        return count;
    }
    
    final int computeAttributesSize(final SymbolTable symbolTable) {
        final byte[] code = null;
        final int codeLength = 0;
        final int maxStack = -1;
        final int maxLocals = -1;
        return this.computeAttributesSize(symbolTable, code, 0, -1, -1);
    }
    
    final int computeAttributesSize(final SymbolTable symbolTable, final byte[] code, final int codeLength, final int maxStack, final int maxLocals) {
        final ClassWriter classWriter = symbolTable.classWriter;
        int size = 0;
        for (Attribute attribute = this; attribute != null; attribute = attribute.nextAttribute) {
            symbolTable.addConstantUtf8(attribute.type);
            size += 6 + attribute.maybeWrite(classWriter, code, codeLength, maxStack, maxLocals).length;
        }
        return size;
    }
    
    static int computeAttributesSize(final SymbolTable symbolTable, final int accessFlags, final int signatureIndex) {
        int size = 0;
        if ((accessFlags & 0x1000) != 0x0 && symbolTable.getMajorVersion() < 49) {
            symbolTable.addConstantUtf8("Synthetic");
            size += 6;
        }
        if (signatureIndex != 0) {
            symbolTable.addConstantUtf8("Signature");
            size += 8;
        }
        if ((accessFlags & 0x20000) != 0x0) {
            symbolTable.addConstantUtf8("Deprecated");
            size += 6;
        }
        return size;
    }
    
    final void putAttributes(final SymbolTable symbolTable, final ByteVector output) {
        final byte[] code = null;
        final int codeLength = 0;
        final int maxStack = -1;
        final int maxLocals = -1;
        this.putAttributes(symbolTable, code, 0, -1, -1, output);
    }
    
    final void putAttributes(final SymbolTable symbolTable, final byte[] code, final int codeLength, final int maxStack, final int maxLocals, final ByteVector output) {
        final ClassWriter classWriter = symbolTable.classWriter;
        for (Attribute attribute = this; attribute != null; attribute = attribute.nextAttribute) {
            final ByteVector attributeContent = attribute.maybeWrite(classWriter, code, codeLength, maxStack, maxLocals);
            output.putShort(symbolTable.addConstantUtf8(attribute.type)).putInt(attributeContent.length);
            output.putByteArray(attributeContent.data, 0, attributeContent.length);
        }
    }
    
    static void putAttributes(final SymbolTable symbolTable, final int accessFlags, final int signatureIndex, final ByteVector output) {
        if ((accessFlags & 0x1000) != 0x0 && symbolTable.getMajorVersion() < 49) {
            output.putShort(symbolTable.addConstantUtf8("Synthetic")).putInt(0);
        }
        if (signatureIndex != 0) {
            output.putShort(symbolTable.addConstantUtf8("Signature")).putInt(2).putShort(signatureIndex);
        }
        if ((accessFlags & 0x20000) != 0x0) {
            output.putShort(symbolTable.addConstantUtf8("Deprecated")).putInt(0);
        }
    }
}
