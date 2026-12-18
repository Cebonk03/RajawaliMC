// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.references;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceKey;

public class Items
{
    public static final ResourceKey<Item> PUMPKIN_SEEDS;
    public static final ResourceKey<Item> MELON_SEEDS;
    
    private static ResourceKey<Item> createKey(final String id) {
        return ResourceKey.create((ResourceKey<? extends Registry<Item>>)Registries.ITEM, Identifier.withDefaultNamespace(id));
    }
    
    static {
        PUMPKIN_SEEDS = createKey("pumpkin_seeds");
        MELON_SEEDS = createKey("melon_seeds");
    }
}
