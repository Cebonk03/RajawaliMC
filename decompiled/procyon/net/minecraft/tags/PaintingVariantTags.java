// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;

public class PaintingVariantTags
{
    public static final TagKey<PaintingVariant> PLACEABLE;
    
    private PaintingVariantTags() {
    }
    
    private static TagKey<PaintingVariant> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<PaintingVariant>>)Registries.PAINTING_VARIANT, Identifier.withDefaultNamespace(name));
    }
    
    static {
        PLACEABLE = create("placeable");
    }
}
