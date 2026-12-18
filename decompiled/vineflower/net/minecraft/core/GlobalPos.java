package net.minecraft.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record GlobalPos(ResourceKey<Level> dimension, BlockPos pos) {
   public static final MapCodec<GlobalPos> MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(GlobalPos::dimension), BlockPos.CODEC.fieldOf("pos").forGetter(GlobalPos::pos)
         )
         .apply(instance, GlobalPos::of)
   );
   public static final Codec<GlobalPos> CODEC = MAP_CODEC.codec();
   public static final StreamCodec<ByteBuf, GlobalPos> STREAM_CODEC = StreamCodec.composite(
      ResourceKey.streamCodec(Registries.DIMENSION), GlobalPos::dimension, BlockPos.STREAM_CODEC, GlobalPos::pos, GlobalPos::of
   );

   @Override
   public boolean equals(Object obj) {
      return this == obj || obj instanceof GlobalPos globalPos && this.dimension.equals(globalPos.dimension) && this.pos.equals(globalPos.pos);
   }

   @Override
   public int hashCode() {
      return this.dimension.hashCode() * 31 + this.pos.hashCode();
   }

   public static GlobalPos of(ResourceKey<Level> dimension, BlockPos pos) {
      return new GlobalPos(dimension, pos);
   }

   @Override
   public String toString() {
      return this.dimension + " " + this.pos;
   }

   public boolean isCloseEnough(ResourceKey<Level> dimension, BlockPos pos, int maxDistance) {
      return this.dimension.equals(dimension) && this.pos.distChessboard(pos) <= maxDistance;
   }
}
