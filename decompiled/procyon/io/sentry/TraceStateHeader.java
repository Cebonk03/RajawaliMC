// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.VisibleForTesting;
import io.sentry.vendor.Base64;
import java.io.IOException;
import java.io.Writer;
import java.io.StringWriter;
import org.jetbrains.annotations.NotNull;
import java.nio.charset.Charset;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public final class TraceStateHeader
{
    public static final String TRACE_STATE_HEADER = "tracestate";
    private static final Charset UTF8_CHARSET;
    @NotNull
    private final String value;
    
    @NotNull
    public static TraceStateHeader fromTraceState(@NotNull final TraceState traceState, @NotNull final ISerializer serializer, @NotNull final ILogger logger) {
        return new TraceStateHeader(base64encode(toJson(traceState, serializer, logger)));
    }
    
    public TraceStateHeader(@NotNull final String value) {
        this.value = value;
    }
    
    @NotNull
    public String getName() {
        return "tracestate";
    }
    
    @NotNull
    public String getValue() {
        return this.value;
    }
    
    @NotNull
    private static String toJson(@NotNull final TraceState traceState, @NotNull final ISerializer serializer, @NotNull final ILogger logger) {
        final StringWriter stringWriter = new StringWriter();
        try {
            serializer.serialize(traceState, stringWriter);
            return stringWriter.toString();
        }
        catch (final IOException e) {
            logger.log(SentryLevel.ERROR, "Failed to serialize trace state header", e);
            return "{}";
        }
    }
    
    @VisibleForTesting
    @NotNull
    static String base64encode(@NotNull final String input) {
        return Base64.encodeToString(input.getBytes(TraceStateHeader.UTF8_CHARSET), 3);
    }
    
    @VisibleForTesting
    @NotNull
    static String base64decode(@NotNull final String input) {
        return new String(Base64.decode(input, 3), TraceStateHeader.UTF8_CHARSET);
    }
    
    static {
        UTF8_CHARSET = Charset.forName("UTF-8");
    }
}
