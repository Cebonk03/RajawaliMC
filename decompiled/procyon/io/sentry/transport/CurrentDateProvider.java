// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.transport;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class CurrentDateProvider implements ICurrentDateProvider
{
    private static final ICurrentDateProvider instance;
    
    public static ICurrentDateProvider getInstance() {
        return CurrentDateProvider.instance;
    }
    
    private CurrentDateProvider() {
    }
    
    @Override
    public final long getCurrentTimeMillis() {
        return System.currentTimeMillis();
    }
    
    static {
        instance = new CurrentDateProvider();
    }
}
