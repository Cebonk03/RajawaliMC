// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.tags;

import net.minecraft.world.level.material.Fluids;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.material.Fluid;

public class FluidTagsProvider extends IntrinsicHolderTagsProvider<Fluid>
{
    public FluidTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> provider) {
        super(output, (ResourceKey<? extends Registry<Fluid>>)Registries.FLUID, provider, fluid -> fluid.builtInRegistryHolder().key());
    }
    
    @Override
    protected void addTags(final HolderLookup.Provider provider) {
        this.tag(FluidTags.WATER).add(Fluids.WATER, Fluids.FLOWING_WATER);
        this.tag(FluidTags.LAVA).add(Fluids.LAVA, Fluids.FLOWING_LAVA);
    }
}
