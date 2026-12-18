// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.util.log;

import java.util.logging.Level;

public enum SparkStaticLogger
{
    private static Logger logger;
    
    public static synchronized void setLogger(final Logger logger) {
        if (SparkStaticLogger.logger == null) {
            SparkStaticLogger.logger = logger;
        }
    }
    
    public static void log(final Level level, final String msg, final Throwable throwable) {
        SparkStaticLogger.logger.log(level, msg, throwable);
    }
    
    public static void log(final Level level, final String msg) {
        SparkStaticLogger.logger.log(level, msg);
    }
    
    static {
        SparkStaticLogger.logger = Logger.FALLBACK;
    }
}
