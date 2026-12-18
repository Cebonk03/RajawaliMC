// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.flag;

import net.minecraft.world.item.Item;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.Set;

public interface FeatureElement
{
    public static final Set<ResourceKey<? extends Registry<? extends FeatureElement>>> FILTERED_REGISTRIES = Set.of(Registries.ITEM, (ResourceKey<Registry<Item>>)Registries.BLOCK, (ResourceKey<Registry<Item>>)Registries.ENTITY_TYPE, (ResourceKey<Registry<Item>>)Registries.GAME_RULE, (ResourceKey<Registry<Item>>)Registries.MENU, (ResourceKey<Registry<Item>>)Registries.POTION, (ResourceKey<Registry<Item>>)Registries.MOB_EFFECT);
    
    FeatureFlagSet requiredFeatures();
    
    default boolean isEnabled(final FeatureFlagSet enabledFeatures) {
        return this.requiredFeatures().isSubsetOf(enabledFeatures);
    }
}
