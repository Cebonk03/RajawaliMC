// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import net.minecraft.world.level.ChunkPos;
import java.util.List;
import com.mojang.serialization.MapCodec;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.Hash;
import net.minecraft.core.BlockPos;

record SavedTick<T>(T type, BlockPos pos, int delay, TickPriority priority) {
    public static final Hash.Strategy<SavedTick<?>> UNIQUE_TICK_HASH;
    
    public static <T> Codec<SavedTick<T>> codec(final Codec<T> typeCodec) {
        final MapCodec<BlockPos> mapCodec = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("x").forGetter(Vec3i::getX), Codec.INT.fieldOf("y").forGetter(Vec3i::getY), Codec.INT.fieldOf("z").forGetter(Vec3i::getZ)).apply(instance, BlockPos::new));
        return RecordCodecBuilder.create(instance -> instance.group(typeCodec.fieldOf("i").forGetter(SavedTick::type), mapCodec.forGetter(SavedTick::pos), Codec.INT.fieldOf("t").forGetter(SavedTick::delay), TickPriority.CODEC.fieldOf("p").forGetter(SavedTick::priority)).apply(instance, SavedTick::new));
    }
    
    public static <T> List<SavedTick<T>> filterTickListForChunk(final List<SavedTick<T>> tickList, final ChunkPos chunkPos) {
        final long packedChunkPos = chunkPos.toLong();
        return tickList.stream().filter(savedTick -> ChunkPos.asLong(savedTick.pos()) == packedChunkPos).toList();
    }
    
    public ScheduledTick<T> unpack(final long gameTime, final long subTickOrder) {
        return new ScheduledTick<T>(this.type, this.pos, gameTime + this.delay, this.priority, subTickOrder);
    }
    
    public static <T> SavedTick<T> probe(final T type, final BlockPos pos) {
        return new SavedTick<T>(type, pos, 0, TickPriority.NORMAL);
    }
    
    static {
        UNIQUE_TICK_HASH = new Hash.Strategy<SavedTick<?>>() {
            @Override
            public int hashCode(final SavedTick<?> savedTick) {
                return 31 * savedTick.pos().hashCode() + savedTick.type().hashCode();
            }
            
            @Override
            public boolean equals(final SavedTick<?> first, final SavedTick<?> second) {
                return first == second || (first != null && second != null && first.type() == second.type() && first.pos().equals(second.pos()));
            }
        };
    }
}
