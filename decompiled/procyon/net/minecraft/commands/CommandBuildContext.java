// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands;

import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.stream.Stream;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.HolderLookup;

public interface CommandBuildContext extends HolderLookup.Provider
{
    default CommandBuildContext simple(final HolderLookup.Provider provider, final FeatureFlagSet enabledFeatures) {
        return new CommandBuildContext() {
            @Override
            public Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys() {
                return provider.listRegistryKeys();
            }
            
            @Override
            public <T> Optional<HolderLookup.RegistryLookup<T>> lookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
                return provider.lookup((ResourceKey<? extends Registry<?>>)registryKey).map(registryLookup -> {
                    final Object val$enabledFeatures = enabledFeatures;
                    return registryLookup.filterFeatures(enabledFeatures);
                });
            }
            
            @Override
            public FeatureFlagSet enabledFeatures() {
                return enabledFeatures;
            }
        };
    }
    
    FeatureFlagSet enabledFeatures();
}
