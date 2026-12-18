// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debugchart;

import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugSubscription;

public enum RemoteDebugSampleType
{
    TICK_TIME(DebugSubscriptions.DEDICATED_SERVER_TICK_TIME);
    
    private final DebugSubscription<?> subscription;
    
    private RemoteDebugSampleType(final DebugSubscription<?> subscription) {
        this.subscription = subscription;
    }
    
    public DebugSubscription<?> subscription() {
        return this.subscription;
    }
}
