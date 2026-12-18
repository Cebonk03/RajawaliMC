// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import org.bukkit.Bukkit;

public final class TraceUtil
{
    public static void dumpTraceForThread(final Thread thread, final String reason) {
        Bukkit.getLogger().warning(thread.getName() + ": " + reason);
        final StackTraceElement[] deobfuscateStacktrace;
        final StackTraceElement[] trace = deobfuscateStacktrace = StacktraceDeobfuscator.INSTANCE.deobfuscateStacktrace(thread.getStackTrace());
        for (int length = deobfuscateStacktrace.length, i = 0; i < length; ++i) {
            final StackTraceElement traceElement = deobfuscateStacktrace[i];
            Bukkit.getLogger().warning("\tat " + String.valueOf(traceElement));
        }
    }
    
    public static void dumpTraceForThread(final String reason) {
        final Throwable thr = new Throwable(reason);
        StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(thr);
        thr.printStackTrace();
    }
    
    public static void printStackTrace(final Throwable thr) {
        StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(thr);
        thr.printStackTrace();
    }
}
