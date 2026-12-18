// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import java.util.Collections;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import java.util.Collection;
import org.jspecify.annotations.NullMarked;

@NullMarked
record PaperPlayerGiveResult(Collection<ItemStack> leftovers, Collection<Item> drops) implements PlayerGiveResult {
    public static final PlayerGiveResult EMPTY;
    
    static {
        EMPTY = new PaperPlayerGiveResult((Collection<ItemStack>)Collections.emptyList(), (Collection<Item>)Collections.emptyList());
    }
}
