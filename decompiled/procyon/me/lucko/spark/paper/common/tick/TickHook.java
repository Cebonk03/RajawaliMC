// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.tick;

public interface TickHook extends AutoCloseable
{
    void start();
    
    void close();
    
    int getCurrentTick();
    
    void addCallback(final Callback p0);
    
    void removeCallback(final Callback p0);
    
    public interface Callback
    {
        void onTick(final int p0);
    }
}
