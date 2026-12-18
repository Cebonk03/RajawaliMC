package net.minecraft.core.dispenser;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.DispenserBlock;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.event.block.BlockDispenseEvent;
import org.slf4j.Logger;

public class ShulkerBoxDispenseBehavior extends OptionalDispenseItemBehavior {
   private static final Logger LOGGER = LogUtils.getLogger();

   @Override
   protected ItemStack execute(BlockSource blockSource, ItemStack item) {
      this.setSuccess(false);
      Item item1 = item.getItem();
      if (item1 instanceof BlockItem) {
         Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
         BlockPos blockPos = blockSource.pos().relative(direction);
         Direction direction1 = blockSource.level().isEmptyBlock(blockPos.below()) ? direction : Direction.UP;
         Block bukkitBlock = CraftBlock.at(blockSource.level(), blockSource.pos());
         CraftItemStack craftItem = CraftItemStack.asCraftMirror(item.copyWithCount(1));
         BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), CraftVector.toBukkit(blockPos));
         blockSource.level().getCraftServer().getPluginManager().callEvent(event);
         if (event.isCancelled()) {
            return item;
         }

         if (!event.getItem().equals(craftItem)) {
            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
            DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
               dispenseBehavior.dispense(blockSource, eventStack);
               return item;
            }
         }

         try {
            this.setSuccess(
               ((BlockItem)item1)
                  .place(new DirectionalPlaceContext(blockSource.level(), blockPos, direction, CraftItemStack.asNMSCopy(event.getItem()), direction1))
                  .consumesAction()
            );
            if (this.isSuccess()) {
               item.shrink(1);
            }
         } catch (Exception var8) {
            LOGGER.error("Error trying to place shulker box at {}", blockPos, var8);
         }
      }

      return item;
   }
}
