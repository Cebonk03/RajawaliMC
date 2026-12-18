package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import java.util.Locale;
import net.minecraft.world.entity.EntityType;

public class ProjectileHitBox extends UniverseSetting {
   @Override
   public void updateSettings() {
      for (String boxConfig : UniverseConfig.projectileHitBox) {
         String[] parts = boxConfig.split(";");
         if (parts.length >= 4 && parts.length <= 5) {
            EntityType.byString(parts[0].toLowerCase(Locale.ROOT)).ifPresent(entityType -> {
               float x;
               float y;
               float z;
               try {
                  x = Float.parseFloat(parts[1]);
                  y = Float.parseFloat(parts[2]);
                  z = Float.parseFloat(parts[3]);
               } catch (NumberFormatException e) {
                  e.printStackTrace();
                  return;
               }

               boolean specific = parts.length == 5;
               if (!specific) {
                  entityType.isProjectileCustomBox = true;
                  entityType.isHitCustomBox = true;
                  entityType.customProjectileBoxX = x;
                  entityType.customProjectileBoxY = y;
                  entityType.customProjectileBoxZ = z;
                  entityType.customHitBoxX = x;
                  entityType.customHitBoxY = y;
                  entityType.customHitBoxZ = z;
               } else {
                  switch (parts[4].toLowerCase(Locale.ROOT)) {
                     case "proj":
                     case "projectile":
                        entityType.isProjectileCustomBox = true;
                        entityType.customProjectileBoxX = x;
                        entityType.customProjectileBoxY = y;
                        entityType.customProjectileBoxZ = z;
                        break;
                     case "hit":
                        entityType.isHitCustomBox = true;
                        entityType.customHitBoxX = x;
                        entityType.customHitBoxY = y;
                        entityType.customHitBoxZ = z;
                  }
               }
            });
         }
      }
   }
}
