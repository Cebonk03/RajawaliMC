/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util;

import io.papermc.paper.util.StacktraceDeobfuscator;
import org.bukkit.Bukkit;

public final class TraceUtil {
    private static transient /* synthetic */ String GxRoVLhOXM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void dumpTraceForThread(Thread thread, String reason) {
        StackTraceElement[] trace;
        Bukkit.getLogger().warning(thread.getName() + ": " + reason);
        for (StackTraceElement traceElement : trace = StacktraceDeobfuscator.INSTANCE.deobfuscateStacktrace(thread.getStackTrace())) {
            Bukkit.getLogger().warning("\tat " + String.valueOf(traceElement));
        }
    }

    public static void dumpTraceForThread(String reason) {
        Throwable thr = new Throwable(reason);
        StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(thr);
        thr.printStackTrace();
    }

    public static void printStackTrace(Throwable thr) {
        StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(thr);
        thr.printStackTrace();
    }
}

