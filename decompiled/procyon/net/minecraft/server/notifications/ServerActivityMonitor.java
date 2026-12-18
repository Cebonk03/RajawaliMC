// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.notifications;

import net.minecraft.util.Util;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public class ServerActivityMonitor
{
    private final long minimumMillisBetweenNotifications;
    private final AtomicLong lastNotificationTime;
    private final AtomicBoolean serverActivity;
    private final NotificationManager notificationManager;
    
    public ServerActivityMonitor(final NotificationManager notificationManager, final int minimumSecondsBetweenNotifications) {
        this.lastNotificationTime = new AtomicLong();
        this.serverActivity = new AtomicBoolean(false);
        this.notificationManager = notificationManager;
        this.minimumMillisBetweenNotifications = TimeUnit.SECONDS.toMillis(minimumSecondsBetweenNotifications);
    }
    
    public void tick() {
        this.processWithRateLimit();
    }
    
    public void reportLoginActivity() {
        this.serverActivity.set(true);
        this.processWithRateLimit();
    }
    
    private void processWithRateLimit() {
        final long millis = Util.getMillis();
        if (this.serverActivity.get() && millis - this.lastNotificationTime.get() >= this.minimumMillisBetweenNotifications) {
            this.notificationManager.serverActivityOccured();
            this.lastNotificationTime.set(Util.getMillis());
        }
        this.serverActivity.set(false);
    }
}
