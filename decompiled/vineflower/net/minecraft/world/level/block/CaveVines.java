package net.minecraft.world.level.block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.event.player.PlayerHarvestBlockEvent;

public interface CaveVines {
   VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);
   BooleanProperty BERRIES = BlockStateProperties.BERRIES;

   static InteractionResult use(Entity entity, BlockState state, Level level, BlockPos pos) {
      if (!state.getValue(BERRIES)) {
         return InteractionResult.PASS;
      }

      if (level instanceof ServerLevel serverLevel) {
         if (!CraftEventFactory.callEntityChangeBlockEvent(entity, pos, state.setValue(BERRIES, false))) {
            return InteractionResult.SUCCESS;
         }

         List<ItemStack> drops = new ArrayList<>();
         Block.dropFromBlockInteractLootTable(
            serverLevel,
            BuiltInLootTables.HARVEST_CAVE_VINE,
            state,
            level.getBlockEntity(pos),
            null,
            entity,
            (serverLevel1, itemStackx) -> drops.add(itemStackx)
         );
         if (entity instanceof Player player) {
            PlayerHarvestBlockEvent event = CraftEventFactory.callPlayerHarvestBlockEvent(level, pos, player, InteractionHand.MAIN_HAND, drops);
            if (event.isCancelled()) {
               return InteractionResult.SUCCESS;
            }

            for (org.bukkit.inventory.ItemStack itemStack : event.getItemsHarvested()) {
               Block.popResource(level, pos, CraftItemStack.asNMSCopy(itemStack));
            }
         } else {
            for (ItemStack itemStack : drops) {
               Block.popResource(level, pos, itemStack);
            }
         }

         float f = Mth.randomBetween(serverLevel.random, 0.8F, 1.2F);
         serverLevel.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, f);
         BlockState blockState = state.setValue(BERRIES, false);
         serverLevel.setBlock(pos, blockState, 2);
         serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, blockState));
      }

      return InteractionResult.SUCCESS;
   }

   static boolean hasGlowBerries(BlockState state) {
      return state.hasProperty(BERRIES) && state.getValue(BERRIES);
   }

   static ToIntFunction<BlockState> emission(int berries) {
      return state -> state.getValue(BlockStateProperties.BERRIES) ? berries : 0;
   }
}
