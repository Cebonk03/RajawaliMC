/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk;

import ca.spottedleaf.moonrise.patches.fast_palette.FastPalette;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;
import net.minecraft.world.level.chunk.MissingPaletteEntryException;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PaletteResize;

public class HashMapPalette<T>
implements Palette<T>,
FastPalette<T> {
    private final CrudeIncrementalIntIdentityHashBiMap<T> values;
    private final int bits;
    private static transient /* synthetic */ String ioJGkgpqpQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public T[] moonrise$getRawPalette(FastPaletteData<T> container) {
        return this.values.moonrise$getRawPalette(container);
    }

    public HashMapPalette(int bits, List<T> values) {
        this(bits);
        values.forEach(this.values::add);
    }

    public HashMapPalette(int bits) {
        this(bits, CrudeIncrementalIntIdentityHashBiMap.create((1 << bits) + 1));
    }

    private HashMapPalette(int bits, CrudeIncrementalIntIdentityHashBiMap<T> values) {
        this.bits = bits;
        this.values = values;
    }

    protected HashMapPalette(int bits, boolean dummy) {
        this.bits = bits;
        this.values = dummy ? null : CrudeIncrementalIntIdentityHashBiMap.create((1 << bits) + 1);
    }

    public static <A> Palette<A> create(int bits, List<A> values) {
        return new HashMapPalette<A>(bits, values);
    }

    @Override
    public int idFor(T state, PaletteResize<T> resizeHandler) {
        int id = this.values.getId(state);
        if (id == -1) {
            id = this.values.size() >= 1 << this.bits ? resizeHandler.onResize(this.bits + 1, state) : this.values.add(state);
        }
        return id;
    }

    @Override
    public boolean maybeHas(Predicate<T> filter) {
        for (int i = 0; i < this.getSize(); ++i) {
            if (!filter.test(this.values.byId(i))) continue;
            return true;
        }
        return false;
    }

    @Override
    public T valueFor(int id) {
        T object = this.values.byId(id);
        if (object == null) {
            throw new MissingPaletteEntryException(id);
        }
        return object;
    }

    @Override
    public void read(FriendlyByteBuf buffer, IdMap<T> map) {
        this.values.clear();
        int varInt = buffer.readVarInt();
        for (int i = 0; i < varInt; ++i) {
            this.values.add(map.byIdOrThrow(buffer.readVarInt()));
        }
    }

    @Override
    public void write(FriendlyByteBuf buffer, IdMap<T> map) {
        int size = this.getSize();
        buffer.writeVarInt(size);
        for (int i = 0; i < size; ++i) {
            buffer.writeVarInt(map.getId(this.values.byId(i)));
        }
    }

    @Override
    public int getSerializedSize(IdMap<T> map) {
        int byteSize = VarInt.getByteSize(this.getSize());
        for (int i = 0; i < this.getSize(); ++i) {
            byteSize += VarInt.getByteSize(map.getId(this.values.byId(i)));
        }
        return byteSize;
    }

    public List<T> getEntries() {
        ArrayList list = new ArrayList();
        this.values.iterator().forEachRemaining(list::add);
        return list;
    }

    @Override
    public int getSize() {
        return this.values.size();
    }

    @Override
    public Palette<T> copy() {
        return new HashMapPalette<T>(this.bits, this.values.copy());
    }
}

