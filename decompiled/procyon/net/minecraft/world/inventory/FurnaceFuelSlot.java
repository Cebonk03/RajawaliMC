// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

public class FurnaceFuelSlot extends Slot
{
    private final AbstractFurnaceMenu menu;
    
    public FurnaceFuelSlot(final AbstractFurnaceMenu furnaceMenu, final Container furnaceContainer, final int slot, final int x, final int y) {
        super(furnaceContainer, slot, x, y);
        this.menu = furnaceMenu;
    }
    
    @Override
    public boolean mayPlace(final ItemStack stack) {
        return this.menu.isFuel(stack) || isBucket(stack);
    }
    
    @Override
    public int getMaxStackSize(final ItemStack stack) {
        return isBucket(stack) ? 1 : super.getMaxStackSize(stack);
    }
    
    public static boolean isBucket(final ItemStack stack) {
        return stack.is(Items.BUCKET);
    }
}
