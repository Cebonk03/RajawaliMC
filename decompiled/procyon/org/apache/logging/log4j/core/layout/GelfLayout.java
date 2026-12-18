// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.layout;

import java.io.Serializable;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.Writer;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.apache.logging.log4j.core.net.Severity;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.core.lookup.StrSubstitutor;
import org.apache.logging.log4j.util.StringBuilderFormattable;
import org.apache.logging.log4j.message.MapMessage;
import org.apache.logging.log4j.util.TriConsumer;
import org.apache.logging.log4j.util.Strings;
import org.apache.logging.log4j.core.util.JsonUtils;
import java.util.zip.DeflaterOutputStream;
import java.io.IOException;
import org.apache.logging.log4j.status.StatusLogger;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.util.Objects;
import org.apache.logging.log4j.core.LogEvent;
import java.util.Collections;
import java.util.Map;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.config.plugins.PluginElement;
import org.apache.logging.log4j.core.config.plugins.PluginAttribute;
import org.apache.logging.log4j.core.util.NetUtils;
import java.nio.charset.StandardCharsets;
import org.apache.logging.log4j.core.layout.internal.ListChecker;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.util.KeyValuePair;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "GelfLayout", category = "Core", elementType = "layout", printObject = true)
public final class GelfLayout extends AbstractStringLayout
{
    private static final char C = ',';
    private static final int COMPRESSION_THRESHOLD = 1024;
    private static final char Q = '\"';
    private static final String QC = "\",";
    private static final String QU = "\"_";
    private final KeyValuePair[] additionalFields;
    private final int compressionThreshold;
    private final GelfLayout.CompressionType compressionType;
    private final String host;
    private final boolean includeStacktrace;
    private final boolean includeThreadContext;
    private final boolean includeMapMessage;
    private final boolean includeNullDelimiter;
    private final boolean includeNewLineDelimiter;
    private final boolean omitEmptyFields;
    private final PatternLayout layout;
    private final GelfLayout.FieldWriter mdcWriter;
    private final GelfLayout.FieldWriter mapWriter;
    private static final ThreadLocal<StringBuilder> messageStringBuilder;
    private static final ThreadLocal<StringBuilder> timestampStringBuilder;
    
    @Deprecated
    public GelfLayout(final String host, final KeyValuePair[] additionalFields, final GelfLayout.CompressionType compressionType, final int compressionThreshold, final boolean includeStacktrace) {
        this(null, host, additionalFields, compressionType, compressionThreshold, includeStacktrace, true, true, false, false, false, null, null, null, "", "");
    }
    
    private GelfLayout(final Configuration config, final String host, final KeyValuePair[] additionalFields, final GelfLayout.CompressionType compressionType, final int compressionThreshold, final boolean includeStacktrace, final boolean includeThreadContext, final boolean includeMapMessage, final boolean includeNullDelimiter, final boolean includeNewLineDelimiter, final boolean omitEmptyFields, final ListChecker mdcChecker, final ListChecker mapChecker, final PatternLayout patternLayout, final String mdcPrefix, final String mapPrefix) {
        super(config, StandardCharsets.UTF_8, null, null);
        this.host = ((host != null) ? host : NetUtils.getLocalHostname());
        this.additionalFields = ((additionalFields != null) ? additionalFields : KeyValuePair.EMPTY_ARRAY);
        if (config == null) {
            for (final KeyValuePair additionalField : this.additionalFields) {
                if (valueNeedsLookup(additionalField.getValue())) {
                    throw new IllegalArgumentException("configuration needs to be set when there are additional fields with variables");
                }
            }
        }
        this.compressionType = compressionType;
        this.compressionThreshold = compressionThreshold;
        this.includeStacktrace = includeStacktrace;
        this.includeThreadContext = includeThreadContext;
        this.includeMapMessage = includeMapMessage;
        this.includeNullDelimiter = includeNullDelimiter;
        this.includeNewLineDelimiter = includeNewLineDelimiter;
        this.omitEmptyFields = omitEmptyFields;
        if (includeNullDelimiter && compressionType != GelfLayout.CompressionType.OFF) {
            throw new IllegalArgumentException("null delimiter cannot be used with compression");
        }
        this.mdcWriter = new GelfLayout.FieldWriter(this, mdcChecker, mdcPrefix);
        this.mapWriter = new GelfLayout.FieldWriter(this, mapChecker, mapPrefix);
        this.layout = patternLayout;
    }
    
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder();
        sb.append("host=").append(this.host);
        sb.append(", compressionType=").append(this.compressionType.toString());
        sb.append(", compressionThreshold=").append(this.compressionThreshold);
        sb.append(", includeStackTrace=").append(this.includeStacktrace);
        sb.append(", includeThreadContext=").append(this.includeThreadContext);
        sb.append(", includeNullDelimiter=").append(this.includeNullDelimiter);
        sb.append(", includeNewLineDelimiter=").append(this.includeNewLineDelimiter);
        final String threadVars = this.mdcWriter.getChecker().toString();
        if (threadVars.length() > 0) {
            sb.append(", ").append(threadVars);
        }
        final String mapVars = this.mapWriter.getChecker().toString();
        if (mapVars.length() > 0) {
            sb.append(", ").append(mapVars);
        }
        if (this.layout != null) {
            sb.append(", PatternLayout{").append(this.layout.toString()).append("}");
        }
        return sb.toString();
    }
    
    @Deprecated
    public static GelfLayout createLayout(@PluginAttribute("host") final String host, @PluginElement("AdditionalField") final KeyValuePair[] additionalFields, @PluginAttribute(value = "compressionType", defaultString = "GZIP") final GelfLayout.CompressionType compressionType, @PluginAttribute(value = "compressionThreshold", defaultInt = 1024) final int compressionThreshold, @PluginAttribute(value = "includeStacktrace", defaultBoolean = true) final boolean includeStacktrace) {
        return new GelfLayout(null, host, additionalFields, compressionType, compressionThreshold, includeStacktrace, true, true, false, false, false, null, null, null, "", "");
    }
    
    @PluginBuilderFactory
    public static <B extends GelfLayout.Builder<B>> B newBuilder() {
        return (B)new GelfLayout.Builder().asBuilder();
    }
    
    @Override
    public Map<String, String> getContentFormat() {
        return Collections.emptyMap();
    }
    
    @Override
    public String getContentType() {
        return "application/json; charset=" + this.getCharset();
    }
    
    @Override
    public byte[] toByteArray(final LogEvent event) {
        final StringBuilder text = this.toText(event, AbstractStringLayout.getStringBuilder(), false);
        final byte[] bytes = this.getBytes(text.toString());
        return (this.compressionType != GelfLayout.CompressionType.OFF && bytes.length > this.compressionThreshold) ? this.compress(bytes) : bytes;
    }
    
    @Override
    public void encode(final LogEvent event, final ByteBufferDestination destination) {
        if (this.compressionType != GelfLayout.CompressionType.OFF) {
            super.encode(event, destination);
            return;
        }
        final StringBuilder text = this.toText(event, AbstractStringLayout.getStringBuilder(), true);
        final Encoder<StringBuilder> helper = this.getStringBuilderEncoder();
        helper.encode(text, destination);
    }
    
    @Override
    public boolean requiresLocation() {
        return Objects.nonNull(this.layout) && this.layout.requiresLocation();
    }
    
    private byte[] compress(final byte[] bytes) {
        try {
            final ByteArrayOutputStream baos = new ByteArrayOutputStream(this.compressionThreshold / 8);
            try (final DeflaterOutputStream stream = this.compressionType.createDeflaterOutputStream((OutputStream)baos)) {
                if (stream == null) {
                    if (stream != null) {
                        stream.close();
                    }
                    return bytes;
                }
                stream.write(bytes);
                stream.finish();
            }
            return baos.toByteArray();
        }
        catch (final IOException e) {
            StatusLogger.getLogger().error(e);
            return bytes;
        }
    }
    
    @Override
    public String toSerializable(final LogEvent event) {
        final StringBuilder text = this.toText(event, AbstractStringLayout.getStringBuilder(), false);
        return text.toString();
    }
    
    private StringBuilder toText(final LogEvent event, final StringBuilder builder, final boolean gcFree) {
        builder.append('{');
        builder.append("\"version\":\"1.1\",");
        builder.append("\"host\":\"");
        JsonUtils.quoteAsString(toNullSafeString(this.host), builder);
        builder.append("\",");
        builder.append("\"timestamp\":").append(formatTimestamp(event.getTimeMillis())).append(',');
        builder.append("\"level\":").append(this.formatLevel(event.getLevel())).append(',');
        if (event.getThreadName() != null) {
            builder.append("\"_thread\":\"");
            JsonUtils.quoteAsString((CharSequence)event.getThreadName(), builder);
            builder.append("\",");
        }
        if (event.getLoggerName() != null) {
            builder.append("\"_logger\":\"");
            JsonUtils.quoteAsString((CharSequence)event.getLoggerName(), builder);
            builder.append("\",");
        }
        String value = null;
        if (this.additionalFields.length > 0) {
            final StrSubstitutor strSubstitutor = this.getConfiguration().getStrSubstitutor();
            for (final KeyValuePair additionalField : this.additionalFields) {
                value = (valueNeedsLookup(additionalField.getValue()) ? strSubstitutor.replace(event, additionalField.getValue()) : additionalField.getValue());
                if (Strings.isNotEmpty(value) || !this.omitEmptyFields) {
                    builder.append("\"_");
                    JsonUtils.quoteAsString((CharSequence)additionalField.getKey(), builder);
                    builder.append("\":\"");
                    JsonUtils.quoteAsString(toNullSafeString(value), builder);
                    builder.append("\",");
                }
            }
        }
        if (this.includeThreadContext) {
            event.getContextData().forEach((TriConsumer<String, ? super Object, StringBuilder>)this.mdcWriter, builder);
        }
        if (this.includeMapMessage && event.getMessage() instanceof MapMessage) {
            ((MapMessage)event.getMessage()).forEach((key, value) -> this.mapWriter.accept(key, value, builder));
        }
        if (event.getThrown() != null || this.layout != null) {
            builder.append("\"full_message\":\"");
            if (this.layout != null) {
                final StringBuilder messageBuffer = getMessageStringBuilder();
                this.layout.serialize(event, messageBuffer);
                JsonUtils.quoteAsString((CharSequence)messageBuffer, builder);
            }
            else if (this.includeStacktrace) {
                JsonUtils.quoteAsString(formatThrowable(event.getThrown()), builder);
            }
            else {
                JsonUtils.quoteAsString((CharSequence)event.getThrown().toString(), builder);
            }
            builder.append("\",");
        }
        builder.append("\"short_message\":\"");
        final Message message = event.getMessage();
        if (message instanceof CharSequence) {
            JsonUtils.quoteAsString((CharSequence)message, builder);
        }
        else if (gcFree && message instanceof StringBuilderFormattable) {
            final StringBuilder messageBuffer2 = getMessageStringBuilder();
            try {
                ((StringBuilderFormattable)message).formatTo(messageBuffer2);
                JsonUtils.quoteAsString((CharSequence)messageBuffer2, builder);
            }
            finally {
                AbstractStringLayout.trimToMaxSize(messageBuffer2);
            }
        }
        else {
            JsonUtils.quoteAsString(toNullSafeString(message.getFormattedMessage()), builder);
        }
        builder.append('\"');
        builder.append('}');
        if (this.includeNullDelimiter) {
            builder.append('\0');
        }
        if (this.includeNewLineDelimiter) {
            builder.append('\n');
        }
        return builder;
    }
    
    private static boolean valueNeedsLookup(final String value) {
        return value != null && value.contains("${");
    }
    
    private static StringBuilder getMessageStringBuilder() {
        StringBuilder result = GelfLayout.messageStringBuilder.get();
        if (result == null) {
            result = new StringBuilder(1024);
            GelfLayout.messageStringBuilder.set(result);
        }
        result.setLength();
        return result;
    }
    
    private static CharSequence toNullSafeString(final CharSequence s) {
        return (s == null) ? "" : s;
    }
    
    static CharSequence formatTimestamp(final long timeMillis) {
        if (timeMillis < 1000L) {
            return "0";
        }
        final StringBuilder builder = getTimestampStringBuilder();
        builder.append(timeMillis);
        builder.insert(builder.length() - 3, '.');
        return builder;
    }
    
    private static StringBuilder getTimestampStringBuilder() {
        StringBuilder result = GelfLayout.timestampStringBuilder.get();
        if (result == null) {
            result = new StringBuilder(20);
            GelfLayout.timestampStringBuilder.set(result);
        }
        result.setLength();
        return result;
    }
    
    private int formatLevel(final Level level) {
        return Severity.getSeverity(level).getCode();
    }
    
    @SuppressFBWarnings(value = { "INFORMATION_EXPOSURE_THROUGH_AN_ERROR_MESSAGE" }, justification = "Log4j prints stacktraces only to logs, which should be private.")
    static CharSequence formatThrowable(final Throwable throwable) {
        final StringWriter sw = new StringWriter(2048);
        final PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        pw.flush();
        return sw.getBuffer();
    }
    
    static {
        messageStringBuilder = new ThreadLocal<StringBuilder>();
        timestampStringBuilder = new ThreadLocal<StringBuilder>();
    }
}
