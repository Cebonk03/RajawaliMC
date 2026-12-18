// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.ItemStack;

public interface ContainerListener
{
    void slotChanged(final AbstractContainerMenu p0, final int p1, final ItemStack p2);
    
    void dataChanged(final AbstractContainerMenu p0, final int p1, final int p2);
    
    default void slotChanged(final AbstractContainerMenu containerToSend, final int dataSlotIndex, final ItemStack oldStack, final ItemStack stack) {
        this.slotChanged(containerToSend, dataSlotIndex, stack);
    }
}
