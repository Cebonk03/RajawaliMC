// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.protocol.SentryStackFrame;
import io.sentry.protocol.SentryStackTrace;
import org.jetbrains.annotations.TestOnly;
import java.util.Iterator;
import java.util.ArrayList;
import org.jetbrains.annotations.Nullable;
import java.util.Map;
import java.util.HashMap;
import io.sentry.protocol.SentryThread;
import java.util.List;
import io.sentry.util.Objects;
import org.jetbrains.annotations.NotNull;

final class SentryThreadFactory
{
    @NotNull
    private final SentryStackTraceFactory sentryStackTraceFactory;
    @NotNull
    private final SentryOptions options;
    
    public SentryThreadFactory(@NotNull final SentryStackTraceFactory sentryStackTraceFactory, @NotNull final SentryOptions options) {
        this.sentryStackTraceFactory = Objects.requireNonNull(sentryStackTraceFactory, "The SentryStackTraceFactory is required.");
        this.options = Objects.requireNonNull(options, "The SentryOptions is required");
    }
    
    @Nullable
    List<SentryThread> getCurrentThread() {
        final Map<Thread, StackTraceElement[]> threads = new HashMap<Thread, StackTraceElement[]>();
        final Thread currentThread = Thread.currentThread();
        threads.put(currentThread, currentThread.getStackTrace());
        return this.getCurrentThreads(threads, null);
    }
    
    @Nullable
    List<SentryThread> getCurrentThreads(@Nullable final List<Long> mechanismThreadIds) {
        return this.getCurrentThreads(Thread.getAllStackTraces(), mechanismThreadIds);
    }
    
    @TestOnly
    @Nullable
    List<SentryThread> getCurrentThreads(@NotNull final Map<Thread, StackTraceElement[]> threads, @Nullable final List<Long> mechanismThreadIds) {
        List<SentryThread> result = null;
        final Thread currentThread = Thread.currentThread();
        if (!threads.isEmpty()) {
            result = new ArrayList<SentryThread>();
            if (!threads.containsKey(currentThread)) {
                threads.put(currentThread, currentThread.getStackTrace());
            }
            for (final Map.Entry<Thread, StackTraceElement[]> item : threads.entrySet()) {
                final Thread thread = item.getKey();
                final boolean crashed = thread == currentThread || (mechanismThreadIds != null && mechanismThreadIds.contains(thread.getId()));
                result.add(this.getSentryThread(crashed, item.getValue(), item.getKey()));
            }
        }
        return result;
    }
    
    @NotNull
    private SentryThread getSentryThread(final boolean crashed, @NotNull final StackTraceElement[] stackFramesElements, @NotNull final Thread thread) {
        final SentryThread sentryThread = new SentryThread();
        sentryThread.setName(thread.getName());
        sentryThread.setPriority(thread.getPriority());
        sentryThread.setId(thread.getId());
        sentryThread.setDaemon(thread.isDaemon());
        sentryThread.setState(thread.getState().name());
        sentryThread.setCrashed(crashed);
        final List<SentryStackFrame> frames = this.sentryStackTraceFactory.getStackFrames(stackFramesElements);
        if (this.options.isAttachStacktrace() && frames != null && !frames.isEmpty()) {
            final SentryStackTrace sentryStackTrace = new SentryStackTrace(frames);
            sentryStackTrace.setSnapshot(true);
            sentryThread.setStacktrace(sentryStackTrace);
        }
        return sentryThread;
    }
}
