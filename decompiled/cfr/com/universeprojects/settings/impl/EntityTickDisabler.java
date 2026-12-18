/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public class EntityTickDisabler
extends UniverseSetting {
    private static transient /* synthetic */ String mNODIBDpdh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void updateSettings() {
        boolean disableAllEntitiesTicking = UniverseConfig.nonTickingEntities.contains("*");
        for (EntityType entityType : BuiltInRegistries.ENTITY_TYPE) {
            if (entityType == EntityType.PLAYER) continue;
            if (disableAllEntitiesTicking) {
                entityType.disabledTicking = true;
                continue;
            }
            String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
            entityType.disabledTicking = UniverseConfig.nonTickingEntities.contains(type);
        }
    }
}

