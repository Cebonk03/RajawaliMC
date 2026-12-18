/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.ticks;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.Hash;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;
import org.jspecify.annotations.Nullable;

public record SavedTick<T>(T type, BlockPos pos, int delay, TickPriority priority) {
    public static final Hash.Strategy<SavedTick<?>> UNIQUE_TICK_HASH = new Hash.Strategy<SavedTick<?>>(){
        private static transient /* synthetic */ String uctwWqbDnV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public int hashCode(SavedTick<?> savedTick) {
            return 31 * savedTick.pos().hashCode() + savedTick.type().hashCode();
        }

        @Override
        public boolean equals(@Nullable SavedTick<?> first, @Nullable SavedTick<?> second) {
            return first == second || first != null && second != null && first.type() == second.type() && first.pos().equals(second.pos());
        }
    };
    private static transient /* synthetic */ String UnzYupsHIj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <T> Codec<SavedTick<T>> codec(Codec<T> typeCodec) {
        MapCodec mapCodec = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)Codec.INT.fieldOf("x")).forGetter(Vec3i::getX), ((MapCodec)Codec.INT.fieldOf("y")).forGetter(Vec3i::getY), ((MapCodec)Codec.INT.fieldOf("z")).forGetter(Vec3i::getZ)).apply((Applicative<BlockPos, ?>)instance, BlockPos::new));
        return RecordCodecBuilder.create(instance -> instance.group(((MapCodec)typeCodec.fieldOf("i")).forGetter(SavedTick::type), mapCodec.forGetter(SavedTick::pos), ((MapCodec)Codec.INT.fieldOf("t")).forGetter(SavedTick::delay), ((MapCodec)TickPriority.CODEC.fieldOf("p")).forGetter(SavedTick::priority)).apply((Applicative<SavedTick, ?>)instance, SavedTick::new));
    }

    public static <T> List<SavedTick<T>> filterTickListForChunk(List<SavedTick<T>> tickList, ChunkPos chunkPos) {
        long packedChunkPos = chunkPos.toLong();
        return tickList.stream().filter(savedTick -> ChunkPos.asLong(savedTick.pos()) == packedChunkPos).toList();
    }

    public ScheduledTick<T> unpack(long gameTime, long subTickOrder) {
        return new ScheduledTick<T>(this.type, this.pos, gameTime + (long)this.delay, this.priority, subTickOrder);
    }

    public static <T> SavedTick<T> probe(T type, BlockPos pos) {
        return new SavedTick<T>(type, pos, 0, TickPriority.NORMAL);
    }
}

