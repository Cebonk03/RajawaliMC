// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuConstructor;

public interface MenuProvider extends MenuConstructor
{
    Component getDisplayName();
}
