// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.references;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.ResourceKey;

public class Blocks
{
    public static final ResourceKey<Block> PUMPKIN;
    public static final ResourceKey<Block> PUMPKIN_STEM;
    public static final ResourceKey<Block> ATTACHED_PUMPKIN_STEM;
    public static final ResourceKey<Block> MELON;
    public static final ResourceKey<Block> MELON_STEM;
    public static final ResourceKey<Block> ATTACHED_MELON_STEM;
    
    private static ResourceKey<Block> createKey(final String id) {
        return ResourceKey.create((ResourceKey<? extends Registry<Block>>)Registries.BLOCK, Identifier.withDefaultNamespace(id));
    }
    
    static {
        PUMPKIN = createKey("pumpkin");
        PUMPKIN_STEM = createKey("pumpkin_stem");
        ATTACHED_PUMPKIN_STEM = createKey("attached_pumpkin_stem");
        MELON = createKey("melon");
        MELON_STEM = createKey("melon_stem");
        ATTACHED_MELON_STEM = createKey("attached_melon_stem");
    }
}
