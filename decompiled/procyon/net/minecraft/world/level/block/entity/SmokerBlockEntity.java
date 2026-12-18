// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class SmokerBlockEntity extends AbstractFurnaceBlockEntity
{
    private static final Component DEFAULT_NAME;
    
    public SmokerBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.SMOKER, pos, blockState, RecipeType.SMOKING);
    }
    
    @Override
    protected Component getDefaultName() {
        return SmokerBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    protected int getBurnDuration(final FuelValues fuelValues, final ItemStack stack) {
        return super.getBurnDuration(fuelValues, stack) / 2;
    }
    
    @Override
    protected AbstractContainerMenu createMenu(final int id, final Inventory player) {
        return new SmokerMenu(id, player, this, super.dataAccess);
    }
    
    static {
        DEFAULT_NAME = Component.translatable("container.smoker");
    }
}
