// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class Containers
{
    public static void dropContents(final Level level, final BlockPos pos, final Container inventory) {
        dropContents(level, pos.getX(), pos.getY(), pos.getZ(), inventory);
    }
    
    public static void dropContents(final Level level, final Entity entityAt, final Container inventory) {
        dropContents(level, entityAt.getX(), entityAt.getY(), entityAt.getZ(), inventory);
    }
    
    private static void dropContents(final Level level, final double x, final double y, final double z, final Container inventory) {
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            dropItemStack(level, x, y, z, inventory.getItem(i));
        }
    }
    
    public static void dropContents(final Level level, final BlockPos pos, final NonNullList<ItemStack> stackList) {
        stackList.forEach(stack -> dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack));
    }
    
    public static void dropItemStack(final Level level, final double x, final double y, final double z, final ItemStack stack) {
        final double d = EntityType.ITEM.getWidth();
        final double d2 = 1.0 - d;
        final double d3 = d / 2.0;
        final double d4 = Math.floor(x) + level.random.nextDouble() * d2 + d3;
        final double d5 = Math.floor(y) + level.random.nextDouble() * d2;
        final double d6 = Math.floor(z) + level.random.nextDouble() * d2 + d3;
        while (!stack.isEmpty()) {
            final ItemEntity itemEntity = new ItemEntity(level, d4, d5, d6, stack.split(level.random.nextInt(21) + 10));
            final float f = 0.05f;
            itemEntity.setDeltaMovement(level.random.triangle(0.0, 0.11485000171139836), level.random.triangle(0.2, 0.11485000171139836), level.random.triangle(0.0, 0.11485000171139836));
            level.addFreshEntity(itemEntity);
        }
    }
    
    public static void updateNeighboursAfterDestroy(final BlockState state, final Level level, final BlockPos pos) {
        level.updateNeighbourForOutputSignal(pos, state.getBlock());
    }
}
