package me.lucko.spark.paper.common.monitor.memory;

import com.sun.management.GarbageCollectionNotificationInfo;

public interface GarbageCollectionMonitor$Listener {
   void onGc(GarbageCollectionNotificationInfo var1);
}
