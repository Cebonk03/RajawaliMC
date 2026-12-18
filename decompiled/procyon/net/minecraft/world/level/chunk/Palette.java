// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import java.util.List;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Predicate;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPalette;

public interface Palette<T> extends FastPalette<T>
{
    int idFor(final T p0, final PaletteResize<T> p1);
    
    boolean maybeHas(final Predicate<T> p0);
    
    T valueFor(final int p0);
    
    void read(final FriendlyByteBuf p0, final IdMap<T> p1);
    
    void write(final FriendlyByteBuf p0, final IdMap<T> p1);
    
    int getSerializedSize(final IdMap<T> p0);
    
    int getSize();
    
    Palette<T> copy();
    
    public interface Factory
    {
         <A> Palette<A> create(final int p0, final List<A> p1);
    }
}
