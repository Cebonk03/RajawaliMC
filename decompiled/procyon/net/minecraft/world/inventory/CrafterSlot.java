// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

public class CrafterSlot extends Slot
{
    private final CrafterMenu menu;
    
    public CrafterSlot(final Container container, final int slot, final int x, final int y, final CrafterMenu menu) {
        super(container, slot, x, y);
        this.menu = menu;
    }
    
    @Override
    public boolean mayPlace(final ItemStack stack) {
        return !this.menu.isSlotDisabled(super.index) && super.mayPlace(stack);
    }
    
    @Override
    public void setChanged() {
        super.setChanged();
        this.menu.slotsChanged(super.container);
    }
}
