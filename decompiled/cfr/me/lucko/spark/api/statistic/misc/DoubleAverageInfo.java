/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.api.statistic.misc;

public interface DoubleAverageInfo {
    public double mean();

    public double max();

    public double min();

    default public double median() {
        return this.percentile(0.5);
    }

    default public double percentile95th() {
        return this.percentile(0.95);
    }

    public double percentile(double var1);
}

