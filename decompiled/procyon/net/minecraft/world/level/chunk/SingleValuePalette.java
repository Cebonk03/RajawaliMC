// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.network.VarInt;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Predicate;
import org.apache.commons.lang3.Validate;
import java.util.List;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPalette;

public class SingleValuePalette<T> implements Palette<T>, FastPalette<T>
{
    private T value;
    private T[] rawPalette;
    
    @Override
    public final T[] moonrise$getRawPalette(final FastPaletteData<T> container) {
        if (this.rawPalette != null) {
            return this.rawPalette;
        }
        return this.rawPalette = (T[])new Object[] { this.value };
    }
    
    public SingleValuePalette(final List<T> values) {
        if (!values.isEmpty()) {
            Validate.isTrue(values.size() <= 1, "Can't initialize SingleValuePalette with %d values.", values.size());
            this.value = values.getFirst();
        }
    }
    
    public static <A> Palette<A> create(final int bits, final List<A> values) {
        return new SingleValuePalette<A>(values);
    }
    
    @Override
    public int idFor(final T state, final PaletteResize<T> resizeHandler) {
        if (this.value != null && this.value != state) {
            return resizeHandler.onResize(1, state);
        }
        this.value = state;
        if (this.rawPalette != null) {
            this.rawPalette[0] = state;
        }
        return 0;
    }
    
    @Override
    public boolean maybeHas(final Predicate<T> filter) {
        if (this.value == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        }
        return filter.test(this.value);
    }
    
    @Override
    public T valueFor(final int id) {
        if (this.value != null && id == 0) {
            return this.value;
        }
        throw new IllegalStateException("Missing Palette entry for id " + id);
    }
    
    @Override
    public void read(final FriendlyByteBuf buffer, final IdMap<T> map) {
        this.value = map.byIdOrThrow(buffer.readVarInt());
        if (this.rawPalette != null) {
            this.rawPalette[0] = this.value;
        }
    }
    
    @Override
    public void write(final FriendlyByteBuf buffer, final IdMap<T> map) {
        if (this.value == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        }
        buffer.writeVarInt(map.getId(this.value));
    }
    
    @Override
    public int getSerializedSize(final IdMap<T> map) {
        if (this.value == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        }
        return VarInt.getByteSize(map.getId(this.value));
    }
    
    @Override
    public int getSize() {
        return 1;
    }
    
    @Override
    public Palette<T> copy() {
        if (this.value == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        }
        return this;
    }
}
