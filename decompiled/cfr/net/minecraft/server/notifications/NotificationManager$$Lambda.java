/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.notifications;

import java.util.function.Consumer;
import net.minecraft.server.notifications.NotificationService;

final class NotificationManager$$Lambda
implements Consumer {
    private static transient /* synthetic */ String fiHzRWyESI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NotificationManager$$Lambda() {
    }

    public void accept(Object object) {
        ((NotificationService)object).serverShuttingDown();
    }
}

