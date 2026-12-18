/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import org.bukkit.Registry;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

public final class EntityTypeModifier
implements IRegistryModifier {
    private int initialEntityTypeCount;
    private static transient /* synthetic */ String AHMUGIMgDp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void bootStrap() {
        DefaultedRegistry<EntityType<?>> entityTypeRegistry = BuiltInRegistries.ENTITY_TYPE;
        IdMap holderIdMap = entityTypeRegistry.asHolderIdMap();
        int len = entityTypeRegistry.size();
        this.initialEntityTypeCount = 0;
        while (this.initialEntityTypeCount < len) {
            Holder entityTypeHolder = holderIdMap.byIdOrThrow(this.initialEntityTypeCount);
            EntityType entityType = (EntityType)entityTypeHolder.value();
            entityType.isRedirectableProjectile = entityType.is(EntityTypeTags.REDIRECTABLE_PROJECTILE);
            entityType.canBurnInDayLight = entityType.is(EntityTypeTags.BURN_IN_DAYLIGHT);
            entityType.canBreatheUnderWater = entityType.is(EntityTypeTags.CAN_BREATHE_UNDER_WATER);
            org.bukkit.entity.EntityType entityType2 = Registry.ENTITY_TYPE.get(CraftNamespacedKey.fromMinecraft(entityTypeRegistry.getResourceKey(entityType).orElseThrow().identifier()));
            ++this.initialEntityTypeCount;
        }
    }

    @Override
    public boolean reloadConditions() {
        return this.initialEntityTypeCount != BuiltInRegistries.ENTITY_TYPE.size();
    }
}

