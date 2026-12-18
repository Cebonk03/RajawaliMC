package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public class EntityDefaultEquipmentPopulationDisabler extends UniverseSetting {
   @Override
   public void updateSettings() {
      boolean allEntities = UniverseConfig.entityDisabledEquipmentPopulation.contains("*");

      for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
         if (allEntities) {
            entityType.disableDefaultEquipmentPopulation = true;
         } else {
            String type = EntityType.getKey(entityType).getPath().toUpperCase(Locale.ROOT);
            entityType.disableDefaultEquipmentPopulation = UniverseConfig.entityDisabledEquipmentPopulation.contains(type);
         }
      }
   }
}
