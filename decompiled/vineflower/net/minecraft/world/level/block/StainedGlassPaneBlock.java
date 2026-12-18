package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class StainedGlassPaneBlock extends IronBarsBlock implements BeaconBeamBlock {
   public static final MapCodec<StainedGlassPaneBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(DyeColor.CODEC.fieldOf("color").forGetter(StainedGlassPaneBlock::getColor), propertiesCodec())
         .apply(instance, StainedGlassPaneBlock::new)
   );
   private final DyeColor color;

   @Override
   public MapCodec<StainedGlassPaneBlock> codec() {
      return CODEC;
   }

   public StainedGlassPaneBlock(DyeColor color, BlockBehaviour.Properties properties) {
      super(properties);
      this.color = color;
      this.registerDefaultState(
         super.stateDefinition
            .any()
            .setValue(CrossCollisionBlock.NORTH, false)
            .setValue(CrossCollisionBlock.EAST, false)
            .setValue(CrossCollisionBlock.SOUTH, false)
            .setValue(CrossCollisionBlock.WEST, false)
            .setValue(CrossCollisionBlock.WATERLOGGED, false)
      );
   }

   @Override
   public DyeColor getColor() {
      return this.color;
   }
}
