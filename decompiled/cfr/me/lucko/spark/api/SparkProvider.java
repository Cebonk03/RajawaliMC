/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.api;

import me.lucko.spark.api.Spark;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class SparkProvider {
    private static Spark instance;
    private static transient /* synthetic */ String AbyfSEjoWJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static @NonNull Spark get() {
        Spark instance = SparkProvider.instance;
        if (instance == null) {
            throw new IllegalStateException("spark has not loaded yet!");
        }
        return instance;
    }

    static void set(Spark impl) {
        instance = impl;
    }

    private SparkProvider() {
        throw new AssertionError();
    }
}

