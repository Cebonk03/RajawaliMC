// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

public class ShulkerBoxSlot extends Slot
{
    public ShulkerBoxSlot(final Container container, final int slot, final int x, final int y) {
        super(container, slot, x, y);
    }
    
    @Override
    public boolean mayPlace(final ItemStack stack) {
        return stack.getItem().canFitInsideContainerItems();
    }
}
