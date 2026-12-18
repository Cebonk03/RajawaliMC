// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

public interface TagVisitor
{
    void visitString(final StringTag p0);
    
    void visitByte(final ByteTag p0);
    
    void visitShort(final ShortTag p0);
    
    void visitInt(final IntTag p0);
    
    void visitLong(final LongTag p0);
    
    void visitFloat(final FloatTag p0);
    
    void visitDouble(final DoubleTag p0);
    
    void visitByteArray(final ByteArrayTag p0);
    
    void visitIntArray(final IntArrayTag p0);
    
    void visitLongArray(final LongArrayTag p0);
    
    void visitList(final ListTag p0);
    
    void visitCompound(final CompoundTag p0);
    
    void visitEnd(final EndTag p0);
}
