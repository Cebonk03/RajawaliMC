package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public class EntityTickDisabler extends UniverseSetting {
   @Override
   public void updateSettings() {
      boolean disableAllEntitiesTicking = UniverseConfig.nonTickingEntities.contains("*");

      for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
         if (entityType != EntityType.PLAYER) {
            if (disableAllEntitiesTicking) {
               entityType.disabledTicking = true;
            } else {
               String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
               entityType.disabledTicking = UniverseConfig.nonTickingEntities.contains(type);
            }
         }
      }
   }
}
