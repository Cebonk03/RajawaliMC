// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.dispenser;

import com.mojang.logging.LogUtils;
import org.bukkit.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

public class ShulkerBoxDispenseBehavior extends OptionalDispenseItemBehavior
{
    private static final Logger LOGGER;
    
    @Override
    protected ItemStack execute(final BlockSource blockSource, final ItemStack item) {
        this.setSuccess(false);
        final Item item2 = item.getItem();
        if (item2 instanceof BlockItem) {
            final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
            final BlockPos blockPos = blockSource.pos().relative(direction);
            final Direction direction2 = blockSource.level().isEmptyBlock(blockPos.below()) ? direction : Direction.UP;
            final Block bukkitBlock = CraftBlock.at(blockSource.level(), blockSource.pos());
            final CraftItemStack craftItem = CraftItemStack.asCraftMirror(item.copyWithCount(1));
            final BlockDispenseEvent event = new BlockDispenseEvent(bukkitBlock, craftItem.clone(), CraftVector.toBukkit(blockPos));
            blockSource.level().getCraftServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return item;
            }
            if (!event.getItem().equals(craftItem)) {
                final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                final DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
                if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                    dispenseBehavior.dispense(blockSource, eventStack);
                    return item;
                }
            }
            try {
                this.setSuccess(((BlockItem)item2).place(new DirectionalPlaceContext(blockSource.level(), blockPos, direction, CraftItemStack.asNMSCopy(event.getItem()), direction2)).consumesAction());
                if (this.isSuccess()) {
                    item.shrink(1);
                }
            }
            catch (final Exception var8) {
                ShulkerBoxDispenseBehavior.LOGGER.error("Error trying to place shulker box at {}", blockPos, var8);
            }
        }
        return item;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
