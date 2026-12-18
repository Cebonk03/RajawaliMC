// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.api;

public final class SparkProvider
{
    private static Spark instance;
    
    public static Spark get() {
        final Spark instance = SparkProvider.instance;
        if (instance == null) {
            throw new IllegalStateException("spark has not loaded yet!");
        }
        return instance;
    }
    
    static void set(final Spark impl) {
        SparkProvider.instance = impl;
    }
    
    private SparkProvider() {
        throw new AssertionError();
    }
}
