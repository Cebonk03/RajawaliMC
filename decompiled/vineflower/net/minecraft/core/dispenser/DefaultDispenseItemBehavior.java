package net.minecraft.core.dispenser;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.event.block.BlockDispenseEvent;

public class DefaultDispenseItemBehavior implements DispenseItemBehavior {
   private static final int DEFAULT_ACCURACY = 6;
   private Direction direction;

   @Override
   public final ItemStack dispense(BlockSource blockSource, ItemStack item) {
      this.direction = blockSource.state().getValue(DispenserBlock.FACING);
      ItemStack itemStack = this.execute(blockSource, item);
      this.playSound(blockSource);
      this.playAnimation(blockSource, this.direction);
      return itemStack;
   }

   protected ItemStack execute(BlockSource blockSource, ItemStack item) {
      Position dispensePosition = DispenserBlock.getDispensePosition(blockSource);
      ItemStack itemStack = item.split(1);
      if (!spawnItem(blockSource.level(), itemStack, 6, this.direction, dispensePosition, blockSource)) {
         item.grow(1);
      }

      return item;
   }

   public static void spawnItem(Level level, ItemStack stack, int speed, Direction facing, Position position) {
      ItemEntity itemEntity = prepareItem(level, stack, speed, facing, position);
      level.addFreshEntity(itemEntity);
   }

   private static ItemEntity prepareItem(Level level, ItemStack stack, int speed, Direction facing, Position position) {
      double d = position.x();
      double d1 = position.y();
      double d2 = position.z();
      if (facing.getAxis() == Direction.Axis.Y) {
         d1 -= 0.125;
      } else {
         d1 -= 0.15625;
      }

      ItemEntity itemEntity = new ItemEntity(level, d, d1, d2, stack);
      double d3 = level.random.nextDouble() * 0.1 + 0.2;
      itemEntity.setDeltaMovement(
         level.random.triangle(facing.getStepX() * d3, 0.0172275 * speed),
         level.random.triangle(0.2, 0.0172275 * speed),
         level.random.triangle(facing.getStepZ() * d3, 0.0172275 * speed)
      );
      return itemEntity;
   }

   public static boolean spawnItem(Level level, ItemStack stack, int speed, Direction facing, Position position, BlockSource blockSource) {
      if (stack.isEmpty()) {
         return true;
      }

      ItemEntity itemEntity = prepareItem(level, stack, speed, facing, position);
      Block block = CraftBlock.at(level, blockSource.pos());
      CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack);
      BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), CraftVector.toBukkit(itemEntity.getDeltaMovement()));
      level.getCraftServer().getPluginManager().callEvent(event);
      if (event.isCancelled()) {
         return false;
      }

      itemEntity.setItem(CraftItemStack.asNMSCopy(event.getItem()));
      itemEntity.setDeltaMovement(CraftVector.toVec3(event.getVelocity()));
      if (blockSource.state().is(Blocks.DISPENSER) && !event.getItem().getType().equals(craftItem.getType())) {
         ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
         DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
         if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior.getClass() != DefaultDispenseItemBehavior.class) {
            dispenseBehavior.dispense(blockSource, eventStack);
         } else {
            level.addFreshEntity(itemEntity);
         }

         return false;
      } else {
         level.addFreshEntity(itemEntity);
         return true;
      }
   }

   protected void playSound(BlockSource blockSource) {
      playDefaultSound(blockSource);
   }

   protected void playAnimation(BlockSource blockSource, Direction direction) {
      playDefaultAnimation(blockSource, direction);
   }

   private static void playDefaultSound(BlockSource blockSource) {
      blockSource.level().levelEvent(1000, blockSource.pos(), 0);
   }

   private static void playDefaultAnimation(BlockSource blockSource, Direction direction) {
      blockSource.level().levelEvent(2000, blockSource.pos(), direction.get3DDataValue());
   }

   protected ItemStack consumeWithRemainder(BlockSource blockSource, ItemStack stack, ItemStack remainder) {
      stack.shrink(1);
      if (stack.isEmpty()) {
         return remainder;
      }

      this.addToInventoryOrDispense(blockSource, remainder);
      return stack;
   }

   private void addToInventoryOrDispense(BlockSource blockSource, ItemStack remainder) {
      ItemStack itemStack = blockSource.blockEntity().insertItem(remainder);
      if (!itemStack.isEmpty()) {
         Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
         spawnItem(blockSource.level(), itemStack, 6, direction, DispenserBlock.getDispensePosition(blockSource));
         playDefaultSound(blockSource);
         playDefaultAnimation(blockSource, direction);
      }
   }
}
