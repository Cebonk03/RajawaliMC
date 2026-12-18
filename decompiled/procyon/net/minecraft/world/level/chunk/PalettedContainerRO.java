// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import com.mojang.serialization.DataResult;
import java.util.stream.LongStream;
import java.util.Optional;
import java.util.List;
import java.util.function.Predicate;
import com.google.common.annotations.VisibleForTesting;
import javax.annotation.Nullable;
import io.papermc.paper.antixray.ChunkPacketInfo;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Consumer;

public interface PalettedContainerRO<T>
{
    T get(final int p0, final int p1, final int p2);
    
    void getAll(final Consumer<T> p0);
    
    @Deprecated
    @DoNotUse
    void write(final FriendlyByteBuf p0);
    
    void write(final FriendlyByteBuf p0, @Nullable final ChunkPacketInfo<T> p1, final int p2);
    
    int getSerializedSize();
    
    @VisibleForTesting
    int bitsPerEntry();
    
    boolean maybeHas(final Predicate<T> p0);
    
    void count(final PalettedContainer.CountConsumer<T> p0);
    
    PalettedContainer<T> copy();
    
    PalettedContainer<T> recreate();
    
    PackedData<T> pack(final Strategy<T> p0);
    
    record PackedData<T>(List<T> paletteEntries, Optional<LongStream> storage, int bitsPerEntry) {
        public static final int UNKNOWN_BITS_PER_ENTRY = -1;
        
        public PackedData(final List<T> paletteEntries, final Optional<LongStream> storage) {
            this(paletteEntries, storage, -1);
        }
    }
    
    public interface Unpacker<T, C extends PalettedContainerRO<T>>
    {
        DataResult<C> read(final Strategy<T> p0, final PackedData<T> p1);
    }
}
