// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.asyncprofiler;

import java.io.IOException;

public interface AsyncProfilerMXBean
{
    void start(final String p0, final long p1) throws IllegalStateException;
    
    void resume(final String p0, final long p1) throws IllegalStateException;
    
    void stop() throws IllegalStateException;
    
    long getSamples();
    
    String getVersion();
    
    String execute(final String p0) throws IllegalArgumentException, IllegalStateException, IOException;
    
    String dumpCollapsed(final Counter p0);
    
    String dumpTraces(final int p0);
    
    String dumpFlat(final int p0);
    
    byte[] dumpOtlp();
}
