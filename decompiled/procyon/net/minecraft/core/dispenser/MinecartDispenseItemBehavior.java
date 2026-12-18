// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.dispenser;

import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.bukkit.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.EntityType;

public class MinecartDispenseItemBehavior extends DefaultDispenseItemBehavior
{
    private final DefaultDispenseItemBehavior defaultDispenseItemBehavior;
    private final EntityType<? extends AbstractMinecart> entityType;
    
    public MinecartDispenseItemBehavior(final EntityType<? extends AbstractMinecart> entityType) {
        this.defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();
        this.entityType = entityType;
    }
    
    public ItemStack execute(final BlockSource blockSource, final ItemStack item) {
        final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
        final ServerLevel serverLevel = blockSource.level();
        final Vec3 vec3 = blockSource.center();
        final double d = vec3.x() + direction.getStepX() * 1.125;
        final double d2 = Math.floor(vec3.y()) + direction.getStepY();
        final double d3 = vec3.z() + direction.getStepZ() * 1.125;
        final BlockPos blockPos = blockSource.pos().relative(direction);
        final BlockState blockState = serverLevel.getBlockState(blockPos);
        double d4;
        if (blockState.is(BlockTags.RAILS)) {
            if (getRailShape(blockState).isSlope()) {
                d4 = 0.6;
            }
            else {
                d4 = 0.1;
            }
        }
        else {
            if (!blockState.isAir()) {
                return this.defaultDispenseItemBehavior.dispense(blockSource, item);
            }
            final BlockState blockState2 = serverLevel.getBlockState(blockPos.below());
            if (!blockState2.is(BlockTags.RAILS)) {
                return this.defaultDispenseItemBehavior.dispense(blockSource, item);
            }
            if (direction != Direction.DOWN && getRailShape(blockState2).isSlope()) {
                d4 = -0.4;
            }
            else {
                d4 = -0.9;
            }
        }
        final Vec3 vec4 = new Vec3(d, d2 + d4, d3);
        ItemStack itemstack1 = item.copyWithCount(1);
        final Block block2 = CraftBlock.at(serverLevel, blockSource.pos());
        final CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);
        final BlockDispenseEvent event = new BlockDispenseEvent(block2, craftItem.clone(), CraftVector.toBukkit(vec4));
        serverLevel.getCraftServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return item;
        }
        boolean shrink = true;
        if (!event.getItem().equals(craftItem)) {
            shrink = false;
            final ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
            final DispenseItemBehavior dispenseItemBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack);
            if (dispenseItemBehavior != DispenseItemBehavior.NOOP && dispenseItemBehavior != this) {
                dispenseItemBehavior.dispense(blockSource, eventStack);
                return item;
            }
        }
        itemstack1 = CraftItemStack.asNMSCopy(event.getItem());
        final AbstractMinecart abstractMinecart = AbstractMinecart.createMinecart(serverLevel, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), this.entityType, EntitySpawnReason.DISPENSER, itemstack1, null);
        if (abstractMinecart != null && serverLevel.addFreshEntity(abstractMinecart) && shrink) {
            item.shrink(1);
        }
        return item;
    }
    
    private static RailShape getRailShape(final BlockState state) {
        final net.minecraft.world.level.block.Block block = state.getBlock();
        RailShape north_SOUTH;
        if (block instanceof final BaseRailBlock baseRailBlock) {
            north_SOUTH = state.getValue(baseRailBlock.getShapeProperty());
        }
        else {
            north_SOUTH = RailShape.NORTH_SOUTH;
        }
        return north_SOUTH;
    }
    
    @Override
    protected void playSound(final BlockSource blockSource) {
        blockSource.level().levelEvent(1000, blockSource.pos(), 0);
    }
}
