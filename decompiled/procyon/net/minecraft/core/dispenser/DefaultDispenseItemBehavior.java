// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.dispenser;

import org.bukkit.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Position;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public class DefaultDispenseItemBehavior implements DispenseItemBehavior
{
    private static final int DEFAULT_ACCURACY = 6;
    private Direction direction;
    
    @Override
    public final ItemStack dispense(final BlockSource blockSource, final ItemStack item) {
        this.direction = blockSource.state().getValue(DispenserBlock.FACING);
        final ItemStack itemStack = this.execute(blockSource, item);
        this.playSound(blockSource);
        this.playAnimation(blockSource, this.direction);
        return itemStack;
    }
    
    protected ItemStack execute(final BlockSource blockSource, final ItemStack item) {
        final Position dispensePosition = DispenserBlock.getDispensePosition(blockSource);
        final ItemStack itemStack = item.split(1);
        if (!spawnItem(blockSource.level(), itemStack, 6, this.direction, dispensePosition, blockSource)) {
            item.grow(1);
        }
        return item;
    }
    
    public static void spawnItem(final Level level, final ItemStack stack, final int speed, final Direction facing, final Position position) {
        final ItemEntity itemEntity = prepareItem(level, stack, speed, facing, position);
        level.addFreshEntity(itemEntity);
    }
    
    private static ItemEntity prepareItem(final Level level, final ItemStack stack, final int speed, final Direction facing, final Position position) {
        final double d = position.x();
        double d2 = position.y();
        final double d3 = position.z();
        if (facing.getAxis() == Direction.Axis.Y) {
            d2 -= 0.125;
        }
        else {
            d2 -= 0.15625;
        }
        final ItemEntity itemEntity = new ItemEntity(level, d, d2, d3, stack);
        final double d4 = level.random.nextDouble() * 0.1 + 0.2;
        itemEntity.setDeltaMovement(level.random.triangle(facing.getStepX() * d4, 0.0172275 * speed), level.random.triangle(0.2, 0.0172275 * speed), level.random.triangle(facing.getStepZ() * d4, 0.0172275 * speed));
        return itemEntity;
    }
    
    public static boolean spawnItem(final Level level, final ItemStack stack, final int speed, final Direction facing, final Position position, final BlockSource blockSource) {
        if (stack.isEmpty()) {
            return true;
        }
        final ItemEntity itemEntity = prepareItem(level, stack, speed, facing, position);
        final Block block = CraftBlock.at(level, blockSource.pos());
        final CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack);
        final BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), CraftVector.toBukkit(itemEntity.getDeltaMovement()));
        level.getCraftServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }
        itemEntity.setItem(CraftItemStack.asNMSCopy(event.getItem()));
        itemEntity.setDeltaMovement(CraftVector.toVec3(event.getVelocity()));
        if (blockSource.state().is(Blocks.DISPENSER) && !event.getItem().getType().equals(craftItem.getType())) {
            final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
            final DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
            if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior.getClass() != DefaultDispenseItemBehavior.class) {
                dispenseBehavior.dispense(blockSource, eventStack);
            }
            else {
                level.addFreshEntity(itemEntity);
            }
            return false;
        }
        level.addFreshEntity(itemEntity);
        return true;
    }
    
    protected void playSound(final BlockSource blockSource) {
        playDefaultSound(blockSource);
    }
    
    protected void playAnimation(final BlockSource blockSource, final Direction direction) {
        playDefaultAnimation(blockSource, direction);
    }
    
    private static void playDefaultSound(final BlockSource blockSource) {
        blockSource.level().levelEvent(1000, blockSource.pos(), 0);
    }
    
    private static void playDefaultAnimation(final BlockSource blockSource, final Direction direction) {
        blockSource.level().levelEvent(2000, blockSource.pos(), direction.get3DDataValue());
    }
    
    protected ItemStack consumeWithRemainder(final BlockSource blockSource, final ItemStack stack, final ItemStack remainder) {
        stack.shrink(1);
        if (stack.isEmpty()) {
            return remainder;
        }
        this.addToInventoryOrDispense(blockSource, remainder);
        return stack;
    }
    
    private void addToInventoryOrDispense(final BlockSource blockSource, final ItemStack remainder) {
        final ItemStack itemStack = blockSource.blockEntity().insertItem(remainder);
        if (!itemStack.isEmpty()) {
            final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
            spawnItem(blockSource.level(), itemStack, 6, direction, DispenserBlock.getDispensePosition(blockSource));
            playDefaultSound(blockSource);
            playDefaultAnimation(blockSource, direction);
        }
    }
}
