package com.universeprojects.util.logcleaner;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.FileCleaner;

public class LogCleaner {
   public static void init() {
      if (UniverseConfig.enableLogCleaner) {
         FileCleaner.cleanFiles("logs", UniverseConfig.maxLogFileAgeInDays, UniverseConfig.maxLogFileCount);
      }
   }
}
