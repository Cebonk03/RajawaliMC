/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.ILogger;
import io.sentry.SentryLevel;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SystemOutLogger
implements ILogger {
    private static transient /* synthetic */ String BPnlLDFllW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void log(@NotNull SentryLevel level, @NotNull String message, Object ... args) {
        System.out.println(String.format("%s: %s", new Object[]{level, String.format(message, args)}));
    }

    @Override
    public void log(@NotNull SentryLevel level, @NotNull String message, @Nullable Throwable throwable) {
        if (throwable == null) {
            this.log(level, message, new Object[0]);
        } else {
            System.out.println(String.format("%s: %s\n%s", new Object[]{level, String.format(message, throwable.toString()), this.captureStackTrace(throwable)}));
        }
    }

    @Override
    public void log(@NotNull SentryLevel level, @Nullable Throwable throwable, @NotNull String message, Object ... args) {
        if (throwable == null) {
            this.log(level, message, args);
        } else {
            System.out.println(String.format("%s: %s \n %s\n%s", new Object[]{level, String.format(message, args), throwable.toString(), this.captureStackTrace(throwable)}));
        }
    }

    @Override
    public boolean isEnabled(@Nullable SentryLevel level) {
        return true;
    }

    @NotNull
    private String captureStackTrace(@NotNull Throwable throwable) {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        throwable.printStackTrace(printWriter);
        return stringWriter.toString();
    }
}

