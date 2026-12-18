// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.tags;

import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.tags.WorldPresetTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

public class WorldPresetTagsProvider extends KeyTagProvider<WorldPreset>
{
    public WorldPresetTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> provider) {
        super(output, Registries.WORLD_PRESET, provider);
    }
    
    @Override
    protected void addTags(final HolderLookup.Provider provider) {
        this.tag(WorldPresetTags.NORMAL).add(WorldPresets.NORMAL).add(WorldPresets.FLAT).add(WorldPresets.LARGE_BIOMES).add(WorldPresets.AMPLIFIED).add(WorldPresets.SINGLE_BIOME_SURFACE);
        this.tag(WorldPresetTags.EXTENDED).addTag(WorldPresetTags.NORMAL).add(WorldPresets.DEBUG);
    }
}
