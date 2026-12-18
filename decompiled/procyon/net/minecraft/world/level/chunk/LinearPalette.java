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

public class LinearPalette<T> implements Palette<T>, FastPalette<T>
{
    private final T[] values;
    private final int bits;
    private int size;
    
    @Override
    public final T[] moonrise$getRawPalette(final FastPaletteData<T> container) {
        return this.values;
    }
    
    private LinearPalette(final int bits, final List<T> values) {
        this.values = (T[])new Object[1 << bits];
        this.bits = bits;
        Validate.isTrue(values.size() <= this.values.length, "Can't initialize LinearPalette of size %d with %d entries", this.values.length, values.size());
        for (int i = 0; i < values.size(); ++i) {
            this.values[i] = values.get(i);
        }
        this.size = values.size();
    }
    
    private LinearPalette(final T[] values, final int bits, final int size) {
        this.values = values;
        this.bits = bits;
        this.size = size;
    }
    
    public static <A> Palette<A> create(final int bits, final List<A> values) {
        return new LinearPalette<A>(bits, values);
    }
    
    @Override
    public int idFor(final T state, final PaletteResize<T> resizeHandler) {
        for (int i = 0; i < this.size; ++i) {
            if (this.values[i] == state) {
                return i;
            }
        }
        final int ix = this.size;
        if (ix < this.values.length) {
            this.values[ix] = state;
            ++this.size;
            return ix;
        }
        return resizeHandler.onResize(this.bits + 1, state);
    }
    
    @Override
    public boolean maybeHas(final Predicate<T> filter) {
        for (int i = 0; i < this.size; ++i) {
            if (filter.test(this.values[i])) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public T valueFor(final int id) {
        if (id >= 0 && id < this.size) {
            return this.values[id];
        }
        throw new MissingPaletteEntryException(id);
    }
    
    @Override
    public void read(final FriendlyByteBuf buffer, final IdMap<T> map) {
        this.size = buffer.readVarInt();
        for (int i = 0; i < this.size; ++i) {
            this.values[i] = map.byIdOrThrow(buffer.readVarInt());
        }
    }
    
    @Override
    public void write(final FriendlyByteBuf buffer, final IdMap<T> map) {
        buffer.writeVarInt(this.size);
        for (int i = 0; i < this.size; ++i) {
            buffer.writeVarInt(map.getId(this.values[i]));
        }
    }
    
    @Override
    public int getSerializedSize(final IdMap<T> map) {
        int byteSize = VarInt.getByteSize(this.getSize());
        for (int i = 0; i < this.getSize(); ++i) {
            byteSize += VarInt.getByteSize(map.getId(this.values[i]));
        }
        return byteSize;
    }
    
    @Override
    public int getSize() {
        return this.size;
    }
    
    @Override
    public Palette<T> copy() {
        return new LinearPalette(this.values.clone(), this.bits, this.size);
    }
}
