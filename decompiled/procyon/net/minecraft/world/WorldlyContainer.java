// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public interface WorldlyContainer extends Container
{
    int[] getSlotsForFace(final Direction p0);
    
    boolean canPlaceItemThroughFace(final int p0, final ItemStack p1, final Direction p2);
    
    boolean canTakeItemThroughFace(final int p0, final ItemStack p1, final Direction p2);
}
