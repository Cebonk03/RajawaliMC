// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.util.log;

import java.util.logging.Level;

public interface Logger
{
    public static final Logger FALLBACK = new Logger() {
        @Override
        public void log(final Level level, final String msg) {
            if (level.intValue() >= 1000) {
                System.err.println(msg);
            }
            else {
                System.out.println(msg);
            }
        }
        
        @Override
        public void log(final Level level, final String msg, final Throwable throwable) {
            if (Logger.isSevere(level)) {
                System.err.println(msg);
                if (throwable != null) {
                    throwable.printStackTrace(System.err);
                }
            }
            else {
                System.out.println(msg);
                if (throwable != null) {
                    throwable.printStackTrace(System.out);
                }
            }
        }
    };
    
    void log(final Level p0, final String p1);
    
    void log(final Level p0, final String p1, final Throwable p2);
    
    default boolean isSevere(final Level level) {
        return level.intValue() >= 1000;
    }
    
    default boolean isWarning(final Level level) {
        return level.intValue() >= 900;
    }
}
