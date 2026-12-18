// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public interface ValueOutput
{
     <T> void store(final String p0, final Codec<T> p1, final T p2);
    
     <T> void storeNullable(final String p0, final Codec<T> p1, final T p2);
    
    @Deprecated
     <T> void store(final MapCodec<T> p0, final T p1);
    
    void putBoolean(final String p0, final boolean p1);
    
    void putByte(final String p0, final byte p1);
    
    void putShort(final String p0, final short p1);
    
    void putInt(final String p0, final int p1);
    
    void putLong(final String p0, final long p1);
    
    void putFloat(final String p0, final float p1);
    
    void putDouble(final String p0, final double p1);
    
    void putString(final String p0, final String p1);
    
    void putIntArray(final String p0, final int[] p1);
    
    ValueOutput child(final String p0);
    
    ValueOutputList childrenList(final String p0);
    
     <T> TypedOutputList<T> list(final String p0, final Codec<T> p1);
    
    void discard(final String p0);
    
    boolean isEmpty();
    
    public interface ValueOutputList
    {
        ValueOutput addChild();
        
        void discardLast();
        
        boolean isEmpty();
    }
    
    public interface TypedOutputList<T>
    {
        void add(final T p0);
        
        boolean isEmpty();
    }
}
