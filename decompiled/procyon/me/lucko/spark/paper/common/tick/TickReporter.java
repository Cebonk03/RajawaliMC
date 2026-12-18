// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.tick;

public interface TickReporter extends AutoCloseable
{
    void start();
    
    void close();
    
    void addCallback(final Callback p0);
    
    void removeCallback(final Callback p0);
    
    public interface Callback
    {
        void onTick(final double p0);
    }
}
