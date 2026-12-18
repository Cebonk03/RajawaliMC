// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.core.registries.Registries;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;

record GlobalPos(ResourceKey<Level> dimension, BlockPos pos) {
    public static final MapCodec<GlobalPos> MAP_CODEC;
    public static final Codec<GlobalPos> CODEC;
    public static final StreamCodec<ByteBuf, GlobalPos> STREAM_CODEC;
    
    @Override
    public boolean equals(final Object obj) {
        if (this != obj) {
            if (obj instanceof final GlobalPos globalPos) {
                if (this.dimension.equals(globalPos.dimension) && this.pos.equals(globalPos.pos)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.dimension.hashCode() * 31 + this.pos.hashCode();
    }
    
    public static GlobalPos of(final ResourceKey<Level> dimension, final BlockPos pos) {
        return new GlobalPos(dimension, pos);
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.dimension) + " " + String.valueOf(this.pos);
    }
    
    public boolean isCloseEnough(final ResourceKey<Level> dimension, final BlockPos pos, final int maxDistance) {
        return this.dimension.equals(dimension) && this.pos.distChessboard(pos) <= maxDistance;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(GlobalPos::dimension), BlockPos.CODEC.fieldOf("pos").forGetter(GlobalPos::pos)).apply(instance, GlobalPos::of));
        CODEC = GlobalPos.MAP_CODEC.codec();
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, ResourceKey<Object>>)ResourceKey.streamCodec((ResourceKey<? extends Registry<Object>>)Registries.DIMENSION), GlobalPos::dimension, (StreamCodec<? super ByteBuf, BlockPos>)BlockPos.STREAM_CODEC, GlobalPos::pos, GlobalPos::of);
    }
}
