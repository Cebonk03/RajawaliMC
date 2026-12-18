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

public class EntityTickDisabler extends UniverseSetting
{
    @Override
    public void updateSettings() {
        final boolean disableAllEntitiesTicking = UniverseConfig.nonTickingEntities.contains("*");
        for (final EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            if (entityType == EntityType.PLAYER) {
                continue;
            }
            if (disableAllEntitiesTicking) {
                entityType.disabledTicking = true;
            }
            else {
                final String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
                entityType.disabledTicking = UniverseConfig.nonTickingEntities.contains(type);
            }
        }
    }
}
