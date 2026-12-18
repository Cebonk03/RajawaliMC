// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.logcleaner;

import com.universeprojects.util.FileCleaner;
import com.universeprojects.config.UniverseConfig;

public class LogCleaner
{
    public static void init() {
        if (!UniverseConfig.enableLogCleaner) {
            return;
        }
        FileCleaner.cleanFiles("logs", UniverseConfig.maxLogFileAgeInDays, UniverseConfig.maxLogFileCount);
    }
}
