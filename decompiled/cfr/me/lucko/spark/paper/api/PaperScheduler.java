/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.api;

public interface PaperScheduler {
    public void executeAsync(Runnable var1);

    public void executeSync(Runnable var1);
}

