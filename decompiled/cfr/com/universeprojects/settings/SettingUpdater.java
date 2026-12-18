/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.settings;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.sentry.SentryManager;
import com.universeprojects.settings.UniverseSetting;
import com.universeprojects.settings.impl.EntityDefaultEquipmentPopulationDisabler;
import com.universeprojects.settings.impl.EntityDynamicBrain;
import com.universeprojects.settings.impl.EntityGoalDisabler;
import com.universeprojects.settings.impl.EntityLoadChunks;
import com.universeprojects.settings.impl.EntityTickDisabler;
import com.universeprojects.settings.impl.EntityTrackingIntervalUpdater;
import com.universeprojects.settings.impl.EntityTrackingRange;
import com.universeprojects.settings.impl.EntityWaterSensitive;
import com.universeprojects.settings.impl.ProjectileHitBox;

public final class SettingUpdater {
    private static final UniverseSetting[] SETTINGS = new UniverseSetting[]{new EntityDynamicBrain(), new EntityDefaultEquipmentPopulationDisabler(), new EntityGoalDisabler(), new EntityLoadChunks(), new EntityTickDisabler(), new EntityTrackingIntervalUpdater(), new EntityTrackingRange(), new EntityWaterSensitive(), new ProjectileHitBox()};
    private static transient /* synthetic */ String PHNpSSwXxy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SettingUpdater() {
    }

    public static void runUpdate() {
        if (UniverseConfig.sentryDSN != null && !UniverseConfig.sentryDSN.isBlank()) {
            SentryManager.init();
        }
        for (UniverseSetting setting : SETTINGS) {
            setting.updateSettings();
        }
    }
}

