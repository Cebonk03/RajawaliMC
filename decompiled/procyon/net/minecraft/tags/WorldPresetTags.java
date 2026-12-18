// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

public class WorldPresetTags
{
    public static final TagKey<WorldPreset> NORMAL;
    public static final TagKey<WorldPreset> EXTENDED;
    
    private WorldPresetTags() {
    }
    
    private static TagKey<WorldPreset> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<WorldPreset>>)Registries.WORLD_PRESET, Identifier.withDefaultNamespace(name));
    }
    
    static {
        NORMAL = create("normal");
        EXTENDED = create("extended");
    }
}
