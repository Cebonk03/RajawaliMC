// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.api;

public interface PaperScheduler
{
    void executeAsync(final Runnable p0);
    
    void executeSync(final Runnable p0);
}
