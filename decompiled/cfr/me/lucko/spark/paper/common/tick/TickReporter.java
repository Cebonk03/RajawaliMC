/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.tick;

public interface TickReporter
extends AutoCloseable {
    public void start();

    @Override
    public void close();

    public void addCallback(Callback var1);

    public void removeCallback(Callback var1);

    public static interface Callback {
        public void onTick(double var1);
    }
}

