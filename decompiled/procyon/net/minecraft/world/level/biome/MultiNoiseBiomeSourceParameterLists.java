// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import net.minecraft.resources.Identifier;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public class MultiNoiseBiomeSourceParameterLists
{
    public static final ResourceKey<MultiNoiseBiomeSourceParameterList> NETHER;
    public static final ResourceKey<MultiNoiseBiomeSourceParameterList> OVERWORLD;
    
    public static void bootstrap(final BootstrapContext<MultiNoiseBiomeSourceParameterList> context) {
        final HolderGetter<Biome> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME);
        context.register(MultiNoiseBiomeSourceParameterLists.NETHER, new MultiNoiseBiomeSourceParameterList(MultiNoiseBiomeSourceParameterList.Preset.NETHER, holderGetter));
        context.register(MultiNoiseBiomeSourceParameterLists.OVERWORLD, new MultiNoiseBiomeSourceParameterList(MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD, holderGetter));
    }
    
    private static ResourceKey<MultiNoiseBiomeSourceParameterList> register(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<MultiNoiseBiomeSourceParameterList>>)Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, Identifier.withDefaultNamespace(name));
    }
    
    static {
        NETHER = register("nether");
        OVERWORLD = register("overworld");
    }
}
