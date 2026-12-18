/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk;

import ca.spottedleaf.moonrise.patches.fast_palette.FastPalette;
import ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.world.level.chunk.MissingPaletteEntryException;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PaletteResize;
import org.apache.commons.lang3.Validate;

public class LinearPalette<T>
implements Palette<T>,
FastPalette<T> {
    private final T[] values;
    private final int bits;
    private int size;
    private static transient /* synthetic */ String vgdQhTddEo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public final T[] moonrise$getRawPalette(FastPaletteData<T> container) {
        return this.values;
    }

    private LinearPalette(int bits, List<T> values) {
        this.values = new Object[1 << bits];
        this.bits = bits;
        Validate.isTrue(values.size() <= this.values.length, "Can't initialize LinearPalette of size %d with %d entries", this.values.length, values.size());
        for (int i = 0; i < values.size(); ++i) {
            this.values[i] = values.get(i);
        }
        this.size = values.size();
    }

    private LinearPalette(T[] values, int bits, int size) {
        this.values = values;
        this.bits = bits;
        this.size = size;
    }

    public static <A> Palette<A> create(int bits, List<A> values) {
        return new LinearPalette<A>(bits, values);
    }

    @Override
    public int idFor(T state, PaletteResize<T> resizeHandler) {
        int ix;
        for (int i = 0; i < this.size; ++i) {
            if (this.values[i] != state) continue;
            return i;
        }
        if ((ix = this.size++) < this.values.length) {
            this.values[ix] = state;
            return ix;
        }
        return resizeHandler.onResize(this.bits + 1, state);
    }

    @Override
    public boolean maybeHas(Predicate<T> filter) {
        for (int i = 0; i < this.size; ++i) {
            if (!filter.test(this.values[i])) continue;
            return true;
        }
        return false;
    }

    @Override
    public T valueFor(int id) {
        if (id >= 0 && id < this.size) {
            return this.values[id];
        }
        throw new MissingPaletteEntryException(id);
    }

    @Override
    public void read(FriendlyByteBuf buffer, IdMap<T> map) {
        this.size = buffer.readVarInt();
        for (int i = 0; i < this.size; ++i) {
            this.values[i] = map.byIdOrThrow(buffer.readVarInt());
        }
    }

    @Override
    public void write(FriendlyByteBuf buffer, IdMap<T> map) {
        buffer.writeVarInt(this.size);
        for (int i = 0; i < this.size; ++i) {
            buffer.writeVarInt(map.getId(this.values[i]));
        }
    }

    @Override
    public int getSerializedSize(IdMap<T> map) {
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
        return new LinearPalette<Object>((Object[])this.values.clone(), this.bits, this.size);
    }
}

