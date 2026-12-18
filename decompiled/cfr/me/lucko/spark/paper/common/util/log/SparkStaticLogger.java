/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.util.log;

import java.util.logging.Level;
import me.lucko.spark.paper.common.util.log.Logger;

public final class SparkStaticLogger
extends Enum<SparkStaticLogger> {
    private static Logger logger;
    private static final /* synthetic */ SparkStaticLogger[] $VALUES;

    public static SparkStaticLogger[] values() {
        return (SparkStaticLogger[])$VALUES.clone();
    }

    public static SparkStaticLogger valueOf(String name) {
        return Enum.valueOf(SparkStaticLogger.class, name);
    }

    public static synchronized void setLogger(Logger logger) {
        if (SparkStaticLogger.logger == null) {
            SparkStaticLogger.logger = logger;
        }
    }

    public static void log(Level level, String msg, Throwable throwable) {
        logger.log(level, msg, throwable);
    }

    public static void log(Level level, String msg) {
        logger.log(level, msg);
    }

    private static /* synthetic */ SparkStaticLogger[] $values() {
        return new SparkStaticLogger[0];
    }

    static {
        $VALUES = SparkStaticLogger.$values();
        logger = Logger.FALLBACK;
    }
}

