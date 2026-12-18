// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.TestOnly;
import java.util.Iterator;
import java.util.Collections;
import java.util.ArrayList;
import io.sentry.protocol.SentryStackFrame;
import org.jetbrains.annotations.Nullable;
import java.util.List;

final class SentryStackTraceFactory
{
    @Nullable
    private final List<String> inAppExcludes;
    @Nullable
    private final List<String> inAppIncludes;
    
    public SentryStackTraceFactory(@Nullable final List<String> inAppExcludes, @Nullable final List<String> inAppIncludes) {
        this.inAppExcludes = inAppExcludes;
        this.inAppIncludes = inAppIncludes;
    }
    
    @Nullable
    List<SentryStackFrame> getStackFrames(@Nullable final StackTraceElement[] elements) {
        List<SentryStackFrame> sentryStackFrames = null;
        if (elements != null && elements.length > 0) {
            sentryStackFrames = new ArrayList<SentryStackFrame>();
            for (final StackTraceElement item : elements) {
                if (item != null) {
                    final String className = item.getClassName();
                    if (!className.startsWith("io.sentry.") || className.startsWith("io.sentry.samples.") || className.startsWith("io.sentry.mobile.")) {
                        final SentryStackFrame sentryStackFrame = new SentryStackFrame();
                        sentryStackFrame.setInApp(this.isInApp(className));
                        sentryStackFrame.setModule(className);
                        sentryStackFrame.setFunction(item.getMethodName());
                        sentryStackFrame.setFilename(item.getFileName());
                        if (item.getLineNumber() >= 0) {
                            sentryStackFrame.setLineno(item.getLineNumber());
                        }
                        sentryStackFrame.setNative(item.isNativeMethod());
                        sentryStackFrames.add(sentryStackFrame);
                    }
                }
            }
            Collections.reverse(sentryStackFrames);
        }
        return sentryStackFrames;
    }
    
    @TestOnly
    boolean isInApp(@Nullable final String className) {
        if (className == null || className.isEmpty()) {
            return true;
        }
        if (this.inAppIncludes != null) {
            for (final String include : this.inAppIncludes) {
                if (className.startsWith(include)) {
                    return true;
                }
            }
        }
        if (this.inAppExcludes != null) {
            for (final String exclude : this.inAppExcludes) {
                if (className.startsWith(exclude)) {
                    return false;
                }
            }
        }
        return false;
    }
}
