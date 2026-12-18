package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public class EntityWaterSensitive extends UniverseSetting {
   @Override
   public void updateSettings() {
      boolean allEntitiesAreWaterSensitive = UniverseConfig.entityWaterSensitive.contains("*");

      for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
         if (allEntitiesAreWaterSensitive) {
            entityType.waterSensitive = true;
         } else {
            String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
            entityType.waterSensitive = UniverseConfig.entityWaterSensitive.contains(type);
         }
      }
   }
}
