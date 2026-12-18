/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public class EntityLoadChunks
extends UniverseSetting {
    private static transient /* synthetic */ String USiPnYUWue = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void updateSettings() {
        boolean allEntitiesLoadChunks = UniverseConfig.entityLoadChunks.contains("*");
        for (EntityType entityType : BuiltInRegistries.ENTITY_TYPE) {
            if (allEntitiesLoadChunks) {
                entityType.loadChunks = true;
                continue;
            }
            String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
            entityType.loadChunks = UniverseConfig.entityLoadChunks.contains(type);
        }
    }
}

