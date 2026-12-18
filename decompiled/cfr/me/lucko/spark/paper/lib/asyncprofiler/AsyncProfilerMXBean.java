/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.asyncprofiler;

import java.io.IOException;
import me.lucko.spark.paper.lib.asyncprofiler.Counter;

public interface AsyncProfilerMXBean {
    public void start(String var1, long var2) throws IllegalStateException;

    public void resume(String var1, long var2) throws IllegalStateException;

    public void stop() throws IllegalStateException;

    public long getSamples();

    public String getVersion();

    public String execute(String var1) throws IllegalArgumentException, IllegalStateException, IOException;

    public String dumpCollapsed(Counter var1);

    public String dumpTraces(int var1);

    public String dumpFlat(int var1);

    public byte[] dumpOtlp();
}

