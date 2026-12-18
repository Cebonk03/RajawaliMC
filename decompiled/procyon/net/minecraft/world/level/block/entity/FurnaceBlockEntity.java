// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class FurnaceBlockEntity extends AbstractFurnaceBlockEntity
{
    private static final Component DEFAULT_NAME;
    
    public FurnaceBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.FURNACE, pos, blockState, RecipeType.SMELTING);
    }
    
    @Override
    protected Component getDefaultName() {
        return FurnaceBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    protected AbstractContainerMenu createMenu(final int id, final Inventory player) {
        return new FurnaceMenu(id, player, this, super.dataAccess);
    }
    
    static {
        DEFAULT_NAME = Component.translatable("container.furnace");
    }
}
