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

public class EntityLoadChunks extends UniverseSetting
{
    @Override
    public void updateSettings() {
        final boolean allEntitiesLoadChunks = UniverseConfig.entityLoadChunks.contains("*");
        for (final EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            if (allEntitiesLoadChunks) {
                entityType.loadChunks = true;
            }
            else {
                final String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
                entityType.loadChunks = UniverseConfig.entityLoadChunks.contains(type);
            }
        }
    }
}
