/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.logcleaner;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.FileCleaner;

public class LogCleaner {
    private static transient /* synthetic */ String MZTLBDhLef = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void init() {
        if (!UniverseConfig.enableLogCleaner) {
            return;
        }
        FileCleaner.cleanFiles("logs", UniverseConfig.maxLogFileAgeInDays, UniverseConfig.maxLogFileCount);
    }
}

