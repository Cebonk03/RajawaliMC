// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.logging;

import org.slf4j.MarkerFactory;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import java.util.function.Supplier;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.config.Configuration;
import org.slf4j.event.Level;
import org.apache.logging.log4j.spi.LoggerContext;
import org.apache.logging.log4j.core.LifeCycle;
import org.apache.logging.log4j.LogManager;
import org.slf4j.Marker;

public class LogUtils
{
    public static final String FATAL_MARKER_ID = "FATAL";
    public static final Marker FATAL_MARKER;
    private static final StackWalker STACK_WALKER;
    
    public static boolean isLoggerActive() {
        final LoggerContext loggerContext = LogManager.getContext();
        if (loggerContext instanceof final LifeCycle lifeCycle) {
            return !lifeCycle.isStopped();
        }
        return true;
    }
    
    public static void configureRootLoggingLevel(final Level level) {
        final org.apache.logging.log4j.core.LoggerContext ctx = (org.apache.logging.log4j.core.LoggerContext)LogManager.getContext(false);
        final Configuration config = ctx.getConfiguration();
        final LoggerConfig loggerConfig = config.getLoggerConfig("");
        loggerConfig.setLevel(convertLevel(level));
        ctx.updateLoggers();
    }
    
    private static org.apache.logging.log4j.Level convertLevel(final Level level) {
        return switch (level) {
            default -> throw new MatchException(null, null);
            case INFO -> org.apache.logging.log4j.Level.INFO;
            case WARN -> org.apache.logging.log4j.Level.WARN;
            case DEBUG -> org.apache.logging.log4j.Level.DEBUG;
            case ERROR -> org.apache.logging.log4j.Level.ERROR;
            case TRACE -> org.apache.logging.log4j.Level.TRACE;
        };
    }
    
    public static Object defer(final Supplier<Object> result) {
        class ToString
        {
            @Override
            public String toString() {
                return result.get().toString();
            }
        }
        return new ToString();
    }
    
    public static Logger getLogger() {
        return LoggerFactory.getLogger(LogUtils.STACK_WALKER.getCallerClass());
    }
    
    public static Logger getClassLogger() {
        return LoggerFactory.getLogger(LogUtils.STACK_WALKER.getCallerClass().getSimpleName());
    }
    
    static {
        FATAL_MARKER = MarkerFactory.getMarker("FATAL");
        STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    }
}
