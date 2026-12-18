// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.settings.impl;

import java.util.Iterator;
import java.util.Locale;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;

public class EntityGoalDisabler extends UniverseSetting
{
    @Override
    public void updateSettings() {
        final boolean allEntitiesLoadChunks = UniverseConfig.entityDisabledGoals.contains("*");
        for (final EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            if (allEntitiesLoadChunks) {
                entityType.disableGoals = true;
            }
            else {
                final String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
                entityType.disableGoals = UniverseConfig.entityDisabledGoals.contains(type);
            }
        }
    }
}
