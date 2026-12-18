// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import java.util.Iterator;
import java.util.ArrayList;
import net.minecraft.network.VarInt;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Predicate;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.List;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPalette;

public class HashMapPalette<T> implements Palette<T>, FastPalette<T>
{
    private final CrudeIncrementalIntIdentityHashBiMap<T> values;
    private final int bits;
    
    @Override
    public T[] moonrise$getRawPalette(final FastPaletteData<T> container) {
        return this.values.moonrise$getRawPalette(container);
    }
    
    public HashMapPalette(final int bits, final List<T> values) {
        this(bits);
        final CrudeIncrementalIntIdentityHashBiMap<T> values2 = this.values;
        Objects.requireNonNull(values2);
        values.forEach(values2::add);
    }
    
    public HashMapPalette(final int bits) {
        this(bits, CrudeIncrementalIntIdentityHashBiMap.create((1 << bits) + 1));
    }
    
    private HashMapPalette(final int bits, final CrudeIncrementalIntIdentityHashBiMap<T> values) {
        this.bits = bits;
        this.values = values;
    }
    
    protected HashMapPalette(final int bits, final boolean dummy) {
        this.bits = bits;
        this.values = (dummy ? null : CrudeIncrementalIntIdentityHashBiMap.create((1 << bits) + 1));
    }
    
    public static <A> Palette<A> create(final int bits, final List<A> values) {
        return new HashMapPalette<A>(bits, values);
    }
    
    @Override
    public int idFor(final T state, final PaletteResize<T> resizeHandler) {
        int id = this.values.getId(state);
        if (id == -1) {
            if (this.values.size() >= 1 << this.bits) {
                id = resizeHandler.onResize(this.bits + 1, state);
            }
            else {
                id = this.values.add(state);
            }
        }
        return id;
    }
    
    @Override
    public boolean maybeHas(final Predicate<T> filter) {
        for (int i = 0; i < this.getSize(); ++i) {
            if (filter.test(this.values.byId(i))) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public T valueFor(final int id) {
        final T object = this.values.byId(id);
        if (object == null) {
            throw new MissingPaletteEntryException(id);
        }
        return object;
    }
    
    @Override
    public void read(final FriendlyByteBuf buffer, final IdMap<T> map) {
        this.values.clear();
        for (int varInt = buffer.readVarInt(), i = 0; i < varInt; ++i) {
            this.values.add(map.byIdOrThrow(buffer.readVarInt()));
        }
    }
    
    @Override
    public void write(final FriendlyByteBuf buffer, final IdMap<T> map) {
        final int size = this.getSize();
        buffer.writeVarInt(size);
        for (int i = 0; i < size; ++i) {
            buffer.writeVarInt(map.getId(this.values.byId(i)));
        }
    }
    
    @Override
    public int getSerializedSize(final IdMap<T> map) {
        int byteSize = VarInt.getByteSize(this.getSize());
        for (int i = 0; i < this.getSize(); ++i) {
            byteSize += VarInt.getByteSize(map.getId(this.values.byId(i)));
        }
        return byteSize;
    }
    
    public List<T> getEntries() {
        final ArrayList<T> list = new ArrayList<T>();
        final Iterator<T> iterator = this.values.iterator();
        final ArrayList<T> obj = list;
        Objects.requireNonNull(obj);
        iterator.forEachRemaining(obj::add);
        return list;
    }
    
    @Override
    public int getSize() {
        return this.values.size();
    }
    
    @Override
    public Palette<T> copy() {
        return new HashMapPalette(this.bits, (CrudeIncrementalIntIdentityHashBiMap<Object>)this.values.copy());
    }
}
