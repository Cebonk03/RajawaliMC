package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.bukkit.World;
import org.bukkit.craftbukkit.util.BlockStateListPopulator;
import org.bukkit.event.world.PortalCreateEvent;

public class EndPlatformFeature extends Feature<NoneFeatureConfiguration> {
   public EndPlatformFeature(Codec<NoneFeatureConfiguration> codec) {
      super(codec);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      createEndPlatform(context.level(), context.origin(), false);
      return true;
   }

   public static void createEndPlatform(ServerLevelAccessor level, BlockPos pos, boolean dropBlocks) {
      createEndPlatform(level, pos, dropBlocks, null);
   }

   public static void createEndPlatform(ServerLevelAccessor level, BlockPos pos, boolean dropBlocks, @Nullable Entity entity) {
      BlockStateListPopulator blockList = new BlockStateListPopulator(level);
      BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();

      for (int i = -2; i <= 2; i++) {
         for (int i1 = -2; i1 <= 2; i1++) {
            for (int i2 = -1; i2 < 3; i2++) {
               BlockPos blockPos = mutableBlockPos.set(pos).move(i1, i2, i);
               Block block = i2 == -1 ? Blocks.OBSIDIAN : Blocks.AIR;
               if (!blockList.getBlockState(blockPos).is(block)) {
                  if (dropBlocks) {
                     blockList.destroyBlock(blockPos, true, null);
                  }

                  blockList.setBlock(blockPos, block.defaultBlockState(), 3);
               }
            }
         }
      }

      if (entity != null) {
         World bworld = level.getLevel().getWorld();
         PortalCreateEvent portalEvent = new PortalCreateEvent(
            blockList.getSnapshotBlocks(), bworld, entity.getBukkitEntity(), PortalCreateEvent.CreateReason.END_PLATFORM
         );
         level.getLevel().getCraftServer().getPluginManager().callEvent(portalEvent);
         if (portalEvent.isCancelled()) {
            return;
         }
      }

      if (dropBlocks) {
         blockList.placeBlocks(state -> level.destroyBlock(state.getPosition(), true, null));
      } else {
         blockList.placeBlocks();
      }
   }
}
