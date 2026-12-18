// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import net.minecraft.world.level.Level;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;

record BlockPositionSource(BlockPos pos) implements PositionSource {
    public static final MapCodec<BlockPositionSource> CODEC;
    public static final StreamCodec<ByteBuf, BlockPositionSource> STREAM_CODEC;
    
    @Override
    public Optional<Vec3> getPosition(final Level level) {
        return Optional.of(Vec3.atCenterOf(this.pos));
    }
    
    @Override
    public PositionSourceType<BlockPositionSource> getType() {
        return PositionSourceType.BLOCK;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockPos.CODEC.fieldOf("pos").forGetter(BlockPositionSource::pos)).apply(instance, BlockPositionSource::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, BlockPos>)BlockPos.STREAM_CODEC, BlockPositionSource::pos, BlockPositionSource::new);
    }
    
    public static class Type implements PositionSourceType<BlockPositionSource>
    {
        @Override
        public MapCodec<BlockPositionSource> codec() {
            return BlockPositionSource.CODEC;
        }
        
        @Override
        public StreamCodec<ByteBuf, BlockPositionSource> streamCodec() {
            return BlockPositionSource.STREAM_CODEC;
        }
    }
}
