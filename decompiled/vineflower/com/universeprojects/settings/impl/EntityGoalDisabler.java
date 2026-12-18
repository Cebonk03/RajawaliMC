package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public class EntityGoalDisabler extends UniverseSetting {
   @Override
   public void updateSettings() {
      boolean allEntitiesLoadChunks = UniverseConfig.entityDisabledGoals.contains("*");

      for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
         if (allEntitiesLoadChunks) {
            entityType.disableGoals = true;
         } else {
            String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
            entityType.disableGoals = UniverseConfig.entityDisabledGoals.contains(type);
         }
      }
   }
}
