// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.tags;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import java.util.List;
import java.util.Set;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.enchantment.Enchantment;

public abstract class EnchantmentTagsProvider extends KeyTagProvider<Enchantment>
{
    public EnchantmentTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.ENCHANTMENT, lookupProvider);
    }
    
    protected void tooltipOrder(final HolderLookup.Provider provider, final ResourceKey<Enchantment>... values) {
        this.tag(EnchantmentTags.TOOLTIP_ORDER).add(values);
        final Set<ResourceKey<Enchantment>> set = Set.of(values);
        final List<String> list = provider.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).listElements().filter(reference -> !set.contains(reference.unwrapKey().get())).map((Function<? super Holder.Reference<Object>, ?>)Holder::getRegisteredName).collect((Collector<? super Object, ?, List<String>>)Collectors.toList());
        if (!list.isEmpty()) {
            throw new IllegalStateException("Not all enchantments were registered for tooltip ordering. Missing: " + String.join(", ", list));
        }
    }
}
