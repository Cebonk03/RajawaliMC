// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

public interface StreamTagVisitor
{
    ValueResult visitEnd();
    
    ValueResult visit(final String p0);
    
    ValueResult visit(final byte p0);
    
    ValueResult visit(final short p0);
    
    ValueResult visit(final int p0);
    
    ValueResult visit(final long p0);
    
    ValueResult visit(final float p0);
    
    ValueResult visit(final double p0);
    
    ValueResult visit(final byte[] p0);
    
    ValueResult visit(final int[] p0);
    
    ValueResult visit(final long[] p0);
    
    ValueResult visitList(final TagType<?> p0, final int p1);
    
    EntryResult visitEntry(final TagType<?> p0);
    
    EntryResult visitEntry(final TagType<?> p0, final String p1);
    
    EntryResult visitElement(final TagType<?> p0, final int p1);
    
    ValueResult visitContainerEnd();
    
    ValueResult visitRootEntry(final TagType<?> p0);
    
    public enum EntryResult
    {
        ENTER, 
        SKIP, 
        BREAK, 
        HALT;
    }
    
    public enum ValueResult
    {
        CONTINUE, 
        BREAK, 
        HALT;
    }
}
