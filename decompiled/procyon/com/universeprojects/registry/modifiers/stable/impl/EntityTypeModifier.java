// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry.modifiers.stable.impl;

import net.minecraft.core.IdMap;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Registry;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import com.universeprojects.registry.modifiers.IRegistryModifier;

public final class EntityTypeModifier implements IRegistryModifier
{
    private int initialEntityTypeCount;
    
    @Override
    public void bootStrap() {
        final net.minecraft.core.Registry<EntityType<?>> entityTypeRegistry = BuiltInRegistries.ENTITY_TYPE;
        final IdMap<Holder<EntityType<?>>> holderIdMap = entityTypeRegistry.asHolderIdMap();
        final int len = entityTypeRegistry.size();
        this.initialEntityTypeCount = 0;
        while (this.initialEntityTypeCount < len) {
            final Holder<EntityType<?>> entityTypeHolder = holderIdMap.byIdOrThrow(this.initialEntityTypeCount);
            final EntityType<?> entityType = entityTypeHolder.value();
            entityType.isRedirectableProjectile = entityType.is(EntityTypeTags.REDIRECTABLE_PROJECTILE);
            entityType.canBurnInDayLight = entityType.is(EntityTypeTags.BURN_IN_DAYLIGHT);
            entityType.canBreatheUnderWater = entityType.is(EntityTypeTags.CAN_BREATHE_UNDER_WATER);
            final org.bukkit.entity.EntityType entityType2 = Registry.ENTITY_TYPE.get(CraftNamespacedKey.fromMinecraft(entityTypeRegistry.getResourceKey(entityType).orElseThrow().identifier()));
            ++this.initialEntityTypeCount;
        }
    }
    
    @Override
    public boolean reloadConditions() {
        return this.initialEntityTypeCount != BuiltInRegistries.ENTITY_TYPE.size();
    }
}
