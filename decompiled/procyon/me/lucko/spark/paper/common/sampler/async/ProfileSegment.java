// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.async;

import java.nio.charset.StandardCharsets;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import me.lucko.spark.paper.common.sampler.async.jfr.JfrReader;

public class ProfileSegment
{
    private static final String UNKNOWN_THREAD_STATE = "<unknown>";
    private final int nativeThreadId;
    private final String threadName;
    private final AsyncStackTraceElement[] stackTrace;
    private final long value;
    private final String threadState;
    private final long time;
    
    private ProfileSegment(final int nativeThreadId, final String threadName, final AsyncStackTraceElement[] stackTrace, final long value, final String threadState, final long time) {
        this.nativeThreadId = nativeThreadId;
        this.threadName = threadName;
        this.stackTrace = stackTrace;
        this.value = value;
        this.threadState = threadState;
        this.time = time;
    }
    
    public int getNativeThreadId() {
        return this.nativeThreadId;
    }
    
    public String getThreadName() {
        return this.threadName;
    }
    
    public AsyncStackTraceElement[] getStackTrace() {
        return this.stackTrace;
    }
    
    public long getValue() {
        return this.value;
    }
    
    public String getThreadState() {
        return this.threadState;
    }
    
    public long getTime() {
        return this.time;
    }
    
    public static ProfileSegment parseSegment(final JfrReader reader, final JfrReader.Event sample, final String threadName, final long value) {
        final JfrReader.StackTrace stackTrace = reader.stackTraces.get(sample.stackTraceId);
        final int len = (stackTrace != null) ? stackTrace.methods.length : 0;
        final AsyncStackTraceElement[] stack = new AsyncStackTraceElement[len];
        for (int i = 0; i < len; ++i) {
            stack[i] = parseStackFrame(reader, stackTrace.methods[i]);
        }
        String threadState = "<unknown>";
        if (sample instanceof JfrReader.ExecutionSample) {
            final JfrReader.ExecutionSample executionSample = (JfrReader.ExecutionSample)sample;
            final Map<Integer, String> threadStateLookup = reader.enums.getOrDefault("jdk.types.ThreadState", (Map<Integer, String>)ImmutableMap.of());
            threadState = threadStateLookup.getOrDefault(executionSample.threadState, "<unknown>");
        }
        return new ProfileSegment(sample.tid, threadName, stack, value, threadState, sample.time);
    }
    
    private static AsyncStackTraceElement parseStackFrame(final JfrReader reader, final long methodId) {
        AsyncStackTraceElement result = reader.stackFrames.get(methodId);
        if (result != null) {
            return result;
        }
        final JfrReader.MethodRef methodRef = reader.methods.get(methodId);
        final JfrReader.ClassRef classRef = reader.classes.get(methodRef.cls);
        final byte[] className = reader.symbols.get(classRef.name);
        final byte[] methodName = reader.symbols.get(methodRef.name);
        if (className == null || className.length == 0) {
            result = new AsyncStackTraceElement("native", new String(methodName, StandardCharsets.UTF_8), null);
        }
        else {
            final byte[] methodDesc = reader.symbols.get(methodRef.sig);
            result = new AsyncStackTraceElement(new String(className, StandardCharsets.UTF_8).replace('/', '.'), new String(methodName, StandardCharsets.UTF_8), new String(methodDesc, StandardCharsets.UTF_8));
        }
        reader.stackFrames.put(methodId, result);
        return result;
    }
}
