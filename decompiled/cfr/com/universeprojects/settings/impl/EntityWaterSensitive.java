/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public class EntityWaterSensitive
extends UniverseSetting {
    private static transient /* synthetic */ String EjRomtpfcX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void updateSettings() {
        boolean allEntitiesAreWaterSensitive = UniverseConfig.entityWaterSensitive.contains("*");
        for (EntityType entityType : BuiltInRegistries.ENTITY_TYPE) {
            if (allEntitiesAreWaterSensitive) {
                entityType.waterSensitive = true;
                continue;
            }
            String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
            entityType.waterSensitive = UniverseConfig.entityWaterSensitive.contains(type);
        }
    }
}

