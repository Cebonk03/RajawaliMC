// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.server.level.ServerLevel;

public interface DebugValueSource
{
    void registerDebugValues(final ServerLevel p0, final Registration p1);
    
    public interface ValueGetter<T>
    {
        T get();
    }
    
    public interface Registration
    {
         <T> void register(final DebugSubscription<T> p0, final ValueGetter<T> p1);
    }
}
