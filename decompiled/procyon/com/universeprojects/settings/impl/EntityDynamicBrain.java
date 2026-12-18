// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.settings.impl;

import java.util.Iterator;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import com.universeprojects.settings.UniverseSetting;

public class EntityDynamicBrain extends UniverseSetting
{
    @Override
    public void updateSettings() {
        final Iterator<Object> iterator = BuiltInRegistries.ENTITY_TYPE.iterator();
        EntityType<?> entityType = null;
        while (iterator.hasNext()) {
            entityType = iterator.next();
            entityType.dabEnabled = true;
        }
        UniverseConfig.dabDisabledEntities.forEach(entity -> EntityType.byString(entity).ifPresent(entityType -> entityType.dabEnabled = false));
    }
}
