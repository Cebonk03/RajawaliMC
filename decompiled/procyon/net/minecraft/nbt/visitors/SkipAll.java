// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt.visitors;

import net.minecraft.nbt.TagType;
import net.minecraft.nbt.StreamTagVisitor;

public interface SkipAll extends StreamTagVisitor
{
    public static final SkipAll INSTANCE = new SkipAll() {};
    
    default ValueResult visitEnd() {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visit(final String entry) {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visit(final byte entry) {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visit(final short entry) {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visit(final int entry) {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visit(final long entry) {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visit(final float entry) {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visit(final double entry) {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visit(final byte[] entry) {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visit(final int[] entry) {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visit(final long[] entry) {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visitList(final TagType<?> type, final int size) {
        return ValueResult.CONTINUE;
    }
    
    default EntryResult visitElement(final TagType<?> type, final int size) {
        return EntryResult.SKIP;
    }
    
    default EntryResult visitEntry(final TagType<?> type) {
        return EntryResult.SKIP;
    }
    
    default EntryResult visitEntry(final TagType<?> type, final String id) {
        return EntryResult.SKIP;
    }
    
    default ValueResult visitContainerEnd() {
        return ValueResult.CONTINUE;
    }
    
    default ValueResult visitRootEntry(final TagType<?> type) {
        return ValueResult.CONTINUE;
    }
}
