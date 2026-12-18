/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.settings.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.UniverseSetting;
import java.util.Locale;
import net.minecraft.world.entity.EntityType;

public class ProjectileHitBox
extends UniverseSetting {
    private static transient /* synthetic */ String EfwfbYuFsn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void updateSettings() {
        for (String boxConfig : UniverseConfig.projectileHitBox) {
            String[] parts = boxConfig.split(";");
            if (parts.length < 4 || parts.length > 5) continue;
            EntityType.byString(parts[0].toLowerCase(Locale.ROOT)).ifPresent(entityType -> {
                boolean specific;
                float z;
                float y;
                float x;
                try {
                    x = Float.parseFloat(parts[1]);
                    y = Float.parseFloat(parts[2]);
                    z = Float.parseFloat(parts[3]);
                }
                catch (NumberFormatException e) {
                    e.printStackTrace();
                    return;
                }
                boolean bl = specific = parts.length == 5;
                if (!specific) {
                    entityType.isProjectileCustomBox = true;
                    entityType.isHitCustomBox = true;
                    entityType.customProjectileBoxX = x;
                    entityType.customProjectileBoxY = y;
                    entityType.customProjectileBoxZ = z;
                    entityType.customHitBoxX = x;
                    entityType.customHitBoxY = y;
                    entityType.customHitBoxZ = z;
                    return;
                }
                switch (parts[4].toLowerCase(Locale.ROOT)) {
                    case "proj": 
                    case "projectile": {
                        entityType.isProjectileCustomBox = true;
                        entityType.customProjectileBoxX = x;
                        entityType.customProjectileBoxY = y;
                        entityType.customProjectileBoxZ = z;
                        break;
                    }
                    case "hit": {
                        entityType.isHitCustomBox = true;
                        entityType.customHitBoxX = x;
                        entityType.customHitBoxY = y;
                        entityType.customHitBoxZ = z;
                        break;
                    }
                }
            });
        }
    }
}

