// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;

@FunctionalInterface
public interface MenuConstructor
{
    AbstractContainerMenu createMenu(final int p0, final Inventory p1, final Player p2);
}
