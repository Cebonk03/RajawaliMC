// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import java.util.Collection;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface PlayerGiveResult
{
    Collection<ItemStack> leftovers();
    
    Collection<Item> drops();
}
