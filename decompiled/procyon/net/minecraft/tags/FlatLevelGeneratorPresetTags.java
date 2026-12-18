// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;

public class FlatLevelGeneratorPresetTags
{
    public static final TagKey<FlatLevelGeneratorPreset> VISIBLE;
    
    private FlatLevelGeneratorPresetTags() {
    }
    
    private static TagKey<FlatLevelGeneratorPreset> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<FlatLevelGeneratorPreset>>)Registries.FLAT_LEVEL_GENERATOR_PRESET, Identifier.withDefaultNamespace(name));
    }
    
    static {
        VISIBLE = create("visible");
    }
}
