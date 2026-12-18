package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public class EntityTrackingIntervalUpdater extends UniverseSetting {
   @Override
   public void updateSettings() {
      for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
         String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
         entityType.updateInterval = UniverseConfig.trackingTickIntervals.getOrDefault(type, entityType.updateInterval);
      }
   }
}
