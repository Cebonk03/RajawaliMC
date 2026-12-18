package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import io.papermc.paper.event.block.PlayerShearBlockEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.BlockHitResult;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

public class PumpkinBlock extends Block {
   public static final MapCodec<PumpkinBlock> CODEC = simpleCodec(PumpkinBlock::new);

   @Override
   public MapCodec<PumpkinBlock> codec() {
      return CODEC;
   }

   protected PumpkinBlock(BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected InteractionResult useItemOn(
      net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (!stack.is(Items.SHEARS)) {
         return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
      } else if (!(level instanceof ServerLevel serverLevel)) {
         return InteractionResult.SUCCESS;
      } else {
         Direction direction = hitResult.getDirection();
         Direction direction1 = direction.getAxis() == Direction.Axis.Y ? player.getDirection().getOpposite() : direction;
         List<ItemStack> drops = new ArrayList<>();
         dropFromBlockInteractLootTable(
            serverLevel,
            BuiltInLootTables.CARVE_PUMPKIN,
            state,
            level.getBlockEntity(pos),
            stack,
            player,
            (serverLevel1, itemStackx) -> drops.add(CraftItemStack.asCraftMirror(itemStackx))
         );
         PlayerShearBlockEvent event = new PlayerShearBlockEvent(
            (org.bukkit.entity.Player)player.getBukkitEntity(),
            CraftBlock.at(level, pos),
            CraftItemStack.asCraftMirror(stack),
            CraftEquipmentSlot.getHand(hand),
            drops
         );
         if (!event.callEvent()) {
            return InteractionResult.PASS;
         }

         for (ItemStack itemStack : event.getDrops()) {
            ItemEntity itemEntity = new ItemEntity(
               level,
               pos.getX() + 0.5 + direction1.getStepX() * 0.65,
               pos.getY() + 0.1,
               pos.getZ() + 0.5 + direction1.getStepZ() * 0.65,
               CraftItemStack.asNMSCopy(itemStack)
            );
            itemEntity.setDeltaMovement(
               0.05 * direction1.getStepX() + level.random.nextDouble() * 0.02, 0.05, 0.05 * direction1.getStepZ() + level.random.nextDouble() * 0.02
            );
            level.addFreshEntity(itemEntity);
         }

         level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
         level.setBlock(pos, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, direction1), 11);
         stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
         level.gameEvent(player, GameEvent.SHEAR, pos);
         player.awardStat(Stats.ITEM_USED.get(Items.SHEARS));
         return InteractionResult.SUCCESS;
      }
   }
}
