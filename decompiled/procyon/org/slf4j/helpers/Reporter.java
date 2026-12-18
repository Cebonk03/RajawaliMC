// 
// Decompiled by Procyon v0.6.0
// 

package org.slf4j.helpers;

import java.io.PrintStream;

public class Reporter
{
    static final String SLF4J_DEBUG_PREFIX = "SLF4J(D): ";
    static final String SLF4J_INFO_PREFIX = "SLF4J(I): ";
    static final String SLF4J_WARN_PREFIX = "SLF4J(W): ";
    static final String SLF4J_ERROR_PREFIX = "SLF4J(E): ";
    public static final String SLF4J_INTERNAL_REPORT_STREAM_KEY = "slf4j.internal.report.stream";
    private static final String[] SYSOUT_KEYS;
    public static final String SLF4J_INTERNAL_VERBOSITY_KEY = "slf4j.internal.verbosity";
    private static final TargetChoice TARGET_CHOICE;
    private static final Level INTERNAL_VERBOSITY;
    
    private static TargetChoice getTargetChoice() {
        final String reportStreamStr = System.getProperty("slf4j.internal.report.stream");
        if (reportStreamStr == null || reportStreamStr.isEmpty()) {
            return TargetChoice.Stderr;
        }
        for (final String s : Reporter.SYSOUT_KEYS) {
            if (s.equalsIgnoreCase(reportStreamStr)) {
                return TargetChoice.Stdout;
            }
        }
        return TargetChoice.Stderr;
    }
    
    private static Level initVerbosity() {
        final String verbosityStr = System.getProperty("slf4j.internal.verbosity");
        if (verbosityStr == null || verbosityStr.isEmpty()) {
            return Level.INFO;
        }
        if (verbosityStr.equalsIgnoreCase("DEBUG")) {
            return Level.DEBUG;
        }
        if (verbosityStr.equalsIgnoreCase("ERROR")) {
            return Level.ERROR;
        }
        if (verbosityStr.equalsIgnoreCase("WARN")) {
            return Level.WARN;
        }
        return Level.INFO;
    }
    
    static boolean isEnabledFor(final Level level) {
        return level.levelInt >= Reporter.INTERNAL_VERBOSITY.levelInt;
    }
    
    private static PrintStream getTarget() {
        switch (Reporter.TARGET_CHOICE.ordinal()) {
            case 1: {
                return System.out;
            }
            default: {
                return System.err;
            }
        }
    }
    
    public static void debug(final String msg) {
        if (isEnabledFor(Level.DEBUG)) {
            getTarget().println("SLF4J(D): " + msg);
        }
    }
    
    public static void info(final String msg) {
        if (isEnabledFor(Level.INFO)) {
            getTarget().println("SLF4J(I): " + msg);
        }
    }
    
    public static final void warn(final String msg) {
        if (isEnabledFor(Level.WARN)) {
            getTarget().println("SLF4J(W): " + msg);
        }
    }
    
    public static final void error(final String msg, final Throwable t) {
        getTarget().println("SLF4J(E): " + msg);
        getTarget().println("SLF4J(E): Reported exception:");
        t.printStackTrace(getTarget());
    }
    
    public static final void error(final String msg) {
        getTarget().println("SLF4J(E): " + msg);
    }
    
    static {
        SYSOUT_KEYS = new String[] { "System.out", "stdout", "sysout" };
        TARGET_CHOICE = getTargetChoice();
        INTERNAL_VERBOSITY = initVerbosity();
    }
    
    private enum Level
    {
        DEBUG(0), 
        INFO(1), 
        WARN(2), 
        ERROR(3);
        
        int levelInt;
        
        private Level(final int levelInt) {
            this.levelInt = levelInt;
        }
        
        private int getLevelInt() {
            return this.levelInt;
        }
    }
    
    private enum TargetChoice
    {
        Stderr, 
        Stdout;
    }
}
