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

public class EntityWaterSensitive extends UniverseSetting
{
    @Override
    public void updateSettings() {
        final boolean allEntitiesAreWaterSensitive = UniverseConfig.entityWaterSensitive.contains("*");
        for (final EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            if (allEntitiesAreWaterSensitive) {
                entityType.waterSensitive = true;
            }
            else {
                final String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
                entityType.waterSensitive = UniverseConfig.entityWaterSensitive.contains(type);
            }
        }
    }
}
