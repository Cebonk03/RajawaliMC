// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.providers.TradeRebalanceEnchantmentProviders;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.RegistrySetBuilder;

public class TradeRebalanceRegistries
{
    private static final RegistrySetBuilder BUILDER;
    
    public static CompletableFuture<RegistrySetBuilder.PatchedRegistries> createLookup(final CompletableFuture<HolderLookup.Provider> provider) {
        return RegistryPatchGenerator.createLookup(provider, TradeRebalanceRegistries.BUILDER);
    }
    
    static {
        BUILDER = new RegistrySetBuilder().add((ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT_PROVIDER, TradeRebalanceEnchantmentProviders::bootstrap);
    }
}
