package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function8;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class GeodeBlockSettings$$Lambda implements Function8 {
   private GeodeBlockSettings$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8) {
      return new GeodeBlockSettings(
         (BlockStateProvider)var1,
         (BlockStateProvider)var2,
         (BlockStateProvider)var3,
         (BlockStateProvider)var4,
         (BlockStateProvider)var5,
         (List<BlockState>)var6,
         (TagKey<Block>)var7,
         (TagKey<Block>)var8
      );
   }
}
