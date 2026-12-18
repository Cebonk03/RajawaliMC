// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.ItemStack;
import java.util.List;

public interface ContainerSynchronizer
{
    void sendInitialData(final AbstractContainerMenu p0, final List<ItemStack> p1, final ItemStack p2, final int[] p3);
    
    void sendSlotChange(final AbstractContainerMenu p0, final int p1, final ItemStack p2);
    
    void sendCarriedChange(final AbstractContainerMenu p0, final ItemStack p1);
    
    void sendDataChange(final AbstractContainerMenu p0, final int p1, final int p2);
    
    RemoteSlot createSlot();
    
    default void sendOffHandSlotChange() {
    }
}
