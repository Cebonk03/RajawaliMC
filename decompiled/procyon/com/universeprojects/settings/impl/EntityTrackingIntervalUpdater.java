// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.settings.impl;

import java.util.Iterator;
import com.universeprojects.config.UniverseConfig;
import java.util.Locale;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import com.universeprojects.settings.UniverseSetting;

public class EntityTrackingIntervalUpdater extends UniverseSetting
{
    @Override
    public void updateSettings() {
        for (final EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            final String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
            entityType.updateInterval = UniverseConfig.trackingTickIntervals.getOrDefault(type, entityType.updateInterval);
        }
    }
}
