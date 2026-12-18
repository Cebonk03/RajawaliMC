// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.BlastFurnaceMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class BlastFurnaceBlockEntity extends AbstractFurnaceBlockEntity
{
    private static final Component DEFAULT_NAME;
    
    public BlastFurnaceBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.BLAST_FURNACE, pos, blockState, RecipeType.BLASTING);
    }
    
    @Override
    protected Component getDefaultName() {
        return BlastFurnaceBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    protected int getBurnDuration(final FuelValues fuelValues, final ItemStack stack) {
        return super.getBurnDuration(fuelValues, stack) / 2;
    }
    
    @Override
    protected AbstractContainerMenu createMenu(final int id, final Inventory player) {
        return new BlastFurnaceMenu(id, player, this, super.dataAccess);
    }
    
    static {
        DEFAULT_NAME = Component.translatable("container.blast_furnace");
    }
}
