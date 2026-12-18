// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import java.util.stream.Stream;
import net.minecraft.core.HolderLookup;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import com.mojang.serialization.Codec;

public interface ValueInput
{
     <T> Optional<T> read(final String p0, final Codec<T> p1);
    
    @Deprecated
     <T> Optional<T> read(final MapCodec<T> p0);
    
    Optional<ValueInput> child(final String p0);
    
    ValueInput childOrEmpty(final String p0);
    
    Optional<ValueInputList> childrenList(final String p0);
    
    ValueInputList childrenListOrEmpty(final String p0);
    
     <T> Optional<TypedInputList<T>> list(final String p0, final Codec<T> p1);
    
     <T> TypedInputList<T> listOrEmpty(final String p0, final Codec<T> p1);
    
    boolean getBooleanOr(final String p0, final boolean p1);
    
    byte getByteOr(final String p0, final byte p1);
    
    int getShortOr(final String p0, final short p1);
    
    Optional<Integer> getInt(final String p0);
    
    int getIntOr(final String p0, final int p1);
    
    long getLongOr(final String p0, final long p1);
    
    Optional<Long> getLong(final String p0);
    
    float getFloatOr(final String p0, final float p1);
    
    double getDoubleOr(final String p0, final double p1);
    
    Optional<String> getString(final String p0);
    
    String getStringOr(final String p0, final String p1);
    
    Optional<int[]> getIntArray(final String p0);
    
    @Deprecated
    HolderLookup.Provider lookup();
    
    public interface ValueInputList extends Iterable<ValueInput>
    {
        boolean isEmpty();
        
        Stream<ValueInput> stream();
    }
    
    public interface TypedInputList<T> extends Iterable<T>
    {
        boolean isEmpty();
        
        Stream<T> stream();
    }
}
