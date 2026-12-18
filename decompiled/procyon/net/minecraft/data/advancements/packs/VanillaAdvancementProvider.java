// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.advancements.packs;

import net.minecraft.data.advancements.AdvancementSubProvider;
import java.util.List;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;

public class VanillaAdvancementProvider
{
    public static AdvancementProvider create(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        return new AdvancementProvider(output, registries, List.of(new VanillaTheEndAdvancements(), new VanillaHusbandryAdvancements(), new VanillaAdventureAdvancements(), new VanillaNetherAdvancements(), new VanillaStoryAdvancements()));
    }
}
