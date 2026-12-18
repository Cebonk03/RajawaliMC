/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.DataResult;
import io.papermc.paper.annotation.DoNotUse;
import io.papermc.paper.antixray.ChunkPacketInfo;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;

public interface PalettedContainerRO<T> {
    public T get(int var1, int var2, int var3);

    public void getAll(Consumer<T> var1);

    @Deprecated
    @DoNotUse
    public void write(FriendlyByteBuf var1);

    public void write(FriendlyByteBuf var1, @Nullable ChunkPacketInfo<T> var2, int var3);

    public int getSerializedSize();

    @VisibleForTesting
    public int bitsPerEntry();

    public boolean maybeHas(Predicate<T> var1);

    public void count(PalettedContainer.CountConsumer<T> var1);

    public PalettedContainer<T> copy();

    public PalettedContainer<T> recreate();

    public PackedData<T> pack(Strategy<T> var1);

    public static interface Unpacker<T, C extends PalettedContainerRO<T>> {
        public DataResult<C> read(Strategy<T> var1, PackedData<T> var2);
    }

    public record PackedData<T>(List<T> paletteEntries, Optional<LongStream> storage, int bitsPerEntry) {
        public static final int UNKNOWN_BITS_PER_ENTRY = -1;
        private static transient /* synthetic */ String XeAzDBRoTI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public PackedData(List<T> paletteEntries, Optional<LongStream> storage) {
            this(paletteEntries, storage, -1);
        }
    }
}

