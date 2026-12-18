/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.palette;

import ca.spottedleaf.moonrise.patches.fast_palette.FastPalette;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.world.level.chunk.HashMapPalette;
import net.minecraft.world.level.chunk.MissingPaletteEntryException;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PaletteResize;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class CompactHashPalette<T>
extends HashMapPalette<T>
implements Palette<T>,
FastPalette<T> {
    private static final int ABSENT_VALUE = -1;
    private final int indexBits;
    private final Reference2IntOpenHashMap<T> table;
    private T[] entries;
    private int size = 0;
    private static transient /* synthetic */ String aIAGaVkxAT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CompactHashPalette(int indexBits, T[] entries, Reference2IntOpenHashMap<T> table, int size) {
        super(size, true);
        this.indexBits = indexBits;
        this.entries = entries;
        this.table = table;
        this.size = size;
    }

    public CompactHashPalette(int bits, List<T> list) {
        this(bits);
        for (T t : list) {
            this.addEntry(t);
        }
    }

    public CompactHashPalette(int bits) {
        super(bits, true);
        this.indexBits = bits;
        int capacity = 1 << bits;
        this.entries = new Object[capacity];
        this.table = new Reference2IntOpenHashMap(capacity, 0.5f);
        this.table.defaultReturnValue(-1);
    }

    @Override
    public T[] moonrise$getRawPalette(FastPaletteData<T> container) {
        return this.entries;
    }

    @Override
    public int idFor(T obj, PaletteResize<T> paletteResize) {
        int id = this.table.getInt(obj);
        if (id == -1) {
            id = this.computeEntry(obj, paletteResize);
        }
        return id;
    }

    @Override
    public boolean maybeHas(Predicate<T> predicate) {
        for (int i = 0; i < this.size; ++i) {
            if (!predicate.test(this.entries[i])) continue;
            return true;
        }
        return false;
    }

    private int computeEntry(T obj, PaletteResize<T> paletteResize) {
        int id = this.addEntry(obj);
        if (id >= 1 << this.indexBits) {
            if (paletteResize == null) {
                throw new IllegalStateException("Cannot grow");
            }
            id = paletteResize.onResize(this.indexBits + 1, obj);
        }
        return id;
    }

    private int addEntry(T obj) {
        int nextId = this.size;
        if (nextId >= this.entries.length) {
            this.resize(this.size);
        }
        this.table.put(obj, nextId);
        this.entries[nextId] = obj;
        ++this.size;
        return nextId;
    }

    private void resize(int neededCapacity) {
        this.entries = Arrays.copyOf(this.entries, HashCommon.nextPowerOfTwo(neededCapacity + 1));
    }

    @Override
    public T valueFor(int id) {
        T[] entries = this.entries;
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
    public void read(FriendlyByteBuf buf, IdMap<T> idMap) {
        this.clear();
        int entryCount = buf.readVarInt();
        for (int i = 0; i < entryCount; ++i) {
            this.addEntry(idMap.byIdOrThrow(buf.readVarInt()));
        }
    }

    @Override
    public void write(FriendlyByteBuf buf, IdMap<T> idMap) {
        int size = this.size;
        buf.writeVarInt(size);
        for (int i = 0; i < size; ++i) {
            buf.writeVarInt(idMap.getId(this.valueFor(i)));
        }
    }

    @Override
    public int getSerializedSize(IdMap<T> idMap) {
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
        return new CompactHashPalette<Object>(this.indexBits, (T[])((Object[])this.entries.clone()), (Reference2IntOpenHashMap<Object>)this.table.clone(), this.size);
    }

    private void clear() {
        Arrays.fill(this.entries, null);
        this.table.clear();
        this.size = 0;
    }

    public List<T> getElements() {
        T[] copy = Arrays.copyOf(this.entries, this.size);
        return Arrays.asList(copy);
    }

    @Override
    public List<T> getEntries() {
        T[] copy = Arrays.copyOf(this.entries, this.size);
        return Arrays.asList(copy);
    }

    public static <A> Palette<A> create(int bits, List<A> list) {
        return new CompactHashPalette<A>(bits, list);
    }
}

