// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.settings;

import com.universeprojects.settings.impl.ProjectileHitBox;
import com.universeprojects.settings.impl.EntityWaterSensitive;
import com.universeprojects.settings.impl.EntityTrackingRange;
import com.universeprojects.settings.impl.EntityTrackingIntervalUpdater;
import com.universeprojects.settings.impl.EntityTickDisabler;
import com.universeprojects.settings.impl.EntityLoadChunks;
import com.universeprojects.settings.impl.EntityGoalDisabler;
import com.universeprojects.settings.impl.EntityDefaultEquipmentPopulationDisabler;
import com.universeprojects.settings.impl.EntityDynamicBrain;
import com.universeprojects.sentry.SentryManager;
import com.universeprojects.config.UniverseConfig;

public final class SettingUpdater
{
    private static final UniverseSetting[] SETTINGS;
    
    private SettingUpdater() {
    }
    
    public static void runUpdate() {
        if (UniverseConfig.sentryDSN != null && !UniverseConfig.sentryDSN.isBlank()) {
            SentryManager.init();
        }
        for (final UniverseSetting setting : SettingUpdater.SETTINGS) {
            setting.updateSettings();
        }
    }
    
    static {
        SETTINGS = new UniverseSetting[] { new EntityDynamicBrain(), new EntityDefaultEquipmentPopulationDisabler(), new EntityGoalDisabler(), new EntityLoadChunks(), new EntityTickDisabler(), new EntityTrackingIntervalUpdater(), new EntityTrackingRange(), new EntityWaterSensitive(), new ProjectileHitBox() };
    }
}
