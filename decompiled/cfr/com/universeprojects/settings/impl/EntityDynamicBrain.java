/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public class EntityDynamicBrain
extends UniverseSetting {
    private static transient /* synthetic */ String gBaxeLosOh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void updateSettings() {
        for (EntityType entityType : BuiltInRegistries.ENTITY_TYPE) {
            entityType.dabEnabled = true;
        }
        UniverseConfig.dabDisabledEntities.forEach(entity -> EntityType.byString(entity).ifPresent(entityType -> {
            entityType.dabEnabled = false;
        }));
    }
}

