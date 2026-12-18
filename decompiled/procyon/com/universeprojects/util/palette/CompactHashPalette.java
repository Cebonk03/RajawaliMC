// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.palette;

import net.minecraft.network.VarInt;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.chunk.MissingPaletteEntryException;
import java.util.Arrays;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.function.Predicate;
import net.minecraft.world.level.chunk.PaletteResize;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData;
import java.util.Iterator;
import java.util.List;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import org.jspecify.annotations.NullMarked;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPalette;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.HashMapPalette;

@NullMarked
public final class CompactHashPalette<T> extends HashMapPalette<T> implements Palette<T>, FastPalette<T>
{
    private static final int ABSENT_VALUE = -1;
    private final int indexBits;
    private final Reference2IntOpenHashMap<T> table;
    private T[] entries;
    private int size;
    
    private CompactHashPalette(final int indexBits, final T[] entries, final Reference2IntOpenHashMap<T> table, final int size) {
        super(size, true);
        this.size = 0;
        this.indexBits = indexBits;
        this.entries = entries;
        this.table = table;
        this.size = size;
    }
    
    public CompactHashPalette(final int bits, final List<T> list) {
        this(bits);
        for (final T t : list) {
            this.addEntry(t);
        }
    }
    
    public CompactHashPalette(final int bits) {
        super(bits, true);
        this.size = 0;
        this.indexBits = bits;
        final int capacity = 1 << bits;
        this.entries = (T[])new Object[capacity];
        (this.table = new Reference2IntOpenHashMap<T>(capacity, 0.5f)).defaultReturnValue(-1);
    }
    
    @Override
    public T[] moonrise$getRawPalette(final FastPaletteData<T> container) {
        return this.entries;
    }
    
    @Override
    public int idFor(final T obj, final PaletteResize<T> paletteResize) {
        int id = this.table.getInt(obj);
        if (id == -1) {
            id = this.computeEntry(obj, paletteResize);
        }
        return id;
    }
    
    @Override
    public boolean maybeHas(final Predicate<T> predicate) {
        for (int i = 0; i < this.size; ++i) {
            if (predicate.test(this.entries[i])) {
                return true;
            }
        }
        return false;
    }
    
    private int computeEntry(final T obj, final PaletteResize<T> paletteResize) {
        int id = this.addEntry(obj);
        if (id >= 1 << this.indexBits) {
            if (paletteResize == null) {
                throw new IllegalStateException("Cannot grow");
            }
            id = paletteResize.onResize(this.indexBits + 1, obj);
        }
        return id;
    }
    
    private int addEntry(final T obj) {
        final int nextId = this.size;
        if (nextId >= this.entries.length) {
            this.resize(this.size);
        }
        this.table.put(obj, nextId);
        this.entries[nextId] = obj;
        ++this.size;
        return nextId;
    }
    
    private void resize(final int neededCapacity) {
        this.entries = Arrays.copyOf(this.entries, HashCommon.nextPowerOfTwo(neededCapacity + 1));
    }
    
    @Override
    public T valueFor(final int id) {
        final T[] entries = this.entries;
        T entry = null;
        if (id >= 0 && id < entries.length) {
            entry = entries[id];
        }
        if (entry != null) {
            return entry;
        }
        throw new MissingPaletteEntryException(id);
    }
    
    @Override
    public void read(final FriendlyByteBuf buf, final IdMap<T> idMap) {
        this.clear();
        for (int entryCount = buf.readVarInt(), i = 0; i < entryCount; ++i) {
            this.addEntry(idMap.byIdOrThrow(buf.readVarInt()));
        }
    }
    
    @Override
    public void write(final FriendlyByteBuf buf, final IdMap<T> idMap) {
        final int size = this.size;
        buf.writeVarInt(size);
        for (int i = 0; i < size; ++i) {
            buf.writeVarInt(idMap.getId(this.valueFor(i)));
        }
    }
    
    @Override
    public int getSerializedSize(final IdMap<T> idMap) {
        int size = VarInt.getByteSize(this.size);
        for (int i = 0; i < this.size; ++i) {
            size += VarInt.getByteSize(idMap.getId(this.valueFor(i)));
        }
        return size;
    }
    
    @Override
    public int getSize() {
        return this.size;
    }
    
    @Override
    public Palette<T> copy() {
        return new CompactHashPalette(this.indexBits, this.entries.clone(), (Reference2IntOpenHashMap<Object>)this.table.clone(), this.size);
    }
    
    private void clear() {
        Arrays.fill(this.entries, null);
        this.table.clear();
        this.size = 0;
    }
    
    public List<T> getElements() {
        final T[] copy = Arrays.copyOf(this.entries, this.size);
        return Arrays.asList(copy);
    }
    
    @Override
    public List<T> getEntries() {
        final T[] copy = Arrays.copyOf(this.entries, this.size);
        return Arrays.asList(copy);
    }
    
    public static <A> Palette<A> create(final int bits, final List<A> list) {
        return new CompactHashPalette<A>(bits, list);
    }
}
