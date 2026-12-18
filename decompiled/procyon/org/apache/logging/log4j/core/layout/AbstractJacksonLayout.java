// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.layout;

import java.io.Serializable;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.core.JsonGenerationException;
import org.apache.logging.log4j.core.lookup.StrSubstitutor;
import java.util.LinkedHashMap;
import org.apache.logging.log4j.message.Message;
import java.util.Map;
import java.io.IOException;
import java.io.Writer;
import org.apache.logging.log4j.core.util.StringBuilderWriter;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.util.KeyValuePair;
import java.nio.charset.Charset;
import org.apache.logging.log4j.core.config.Configuration;
import com.fasterxml.jackson.databind.ObjectWriter;

abstract class AbstractJacksonLayout extends AbstractStringLayout
{
    protected static final String DEFAULT_EOL = "\r\n";
    protected static final String COMPACT_EOL = "";
    protected final String eol;
    protected final ObjectWriter objectWriter;
    protected final boolean compact;
    protected final boolean complete;
    protected final boolean includeNullDelimiter;
    protected final AbstractJacksonLayout.ResolvableKeyValuePair[] additionalFields;
    
    @Deprecated
    protected AbstractJacksonLayout(final Configuration config, final ObjectWriter objectWriter, final Charset charset, final boolean compact, final boolean complete, final boolean eventEol, final Serializer headerSerializer, final Serializer footerSerializer) {
        this(config, objectWriter, charset, compact, complete, eventEol, headerSerializer, footerSerializer, false);
    }
    
    @Deprecated
    protected AbstractJacksonLayout(final Configuration config, final ObjectWriter objectWriter, final Charset charset, final boolean compact, final boolean complete, final boolean eventEol, final Serializer headerSerializer, final Serializer footerSerializer, final boolean includeNullDelimiter) {
        this(config, objectWriter, charset, compact, complete, eventEol, null, headerSerializer, footerSerializer, includeNullDelimiter, null);
    }
    
    protected AbstractJacksonLayout(final Configuration config, final ObjectWriter objectWriter, final Charset charset, final boolean compact, final boolean complete, final boolean eventEol, final String endOfLine, final Serializer headerSerializer, final Serializer footerSerializer, final boolean includeNullDelimiter, final KeyValuePair[] additionalFields) {
        super(config, charset, headerSerializer, footerSerializer);
        this.objectWriter = objectWriter;
        this.compact = compact;
        this.complete = complete;
        this.eol = ((endOfLine != null) ? endOfLine : ((compact && !eventEol) ? "" : "\r\n"));
        this.includeNullDelimiter = includeNullDelimiter;
        this.additionalFields = prepareAdditionalFields(config, additionalFields);
    }
    
    protected static boolean valueNeedsLookup(final String value) {
        return value != null && value.contains("${");
    }
    
    private static AbstractJacksonLayout.ResolvableKeyValuePair[] prepareAdditionalFields(final Configuration config, final KeyValuePair[] additionalFields) {
        if (additionalFields == null || additionalFields.length == 0) {
            return AbstractJacksonLayout.ResolvableKeyValuePair.EMPTY_ARRAY;
        }
        final AbstractJacksonLayout.ResolvableKeyValuePair[] resolvableFields = new AbstractJacksonLayout.ResolvableKeyValuePair[additionalFields.length];
        for (int i = 0; i < additionalFields.length; ++i) {
            final AbstractJacksonLayout.ResolvableKeyValuePair[] array = resolvableFields;
            final int n = i;
            final AbstractJacksonLayout.ResolvableKeyValuePair resolvableKeyValuePair = new AbstractJacksonLayout.ResolvableKeyValuePair(additionalFields[i]);
            array[n] = resolvableKeyValuePair;
            final AbstractJacksonLayout.ResolvableKeyValuePair resolvable = resolvableKeyValuePair;
            if (config == null && resolvable.valueNeedsLookup) {
                throw new IllegalArgumentException("configuration needs to be set when there are additional fields with variables");
            }
        }
        return resolvableFields;
    }
    
    @Override
    public String toSerializable(final LogEvent event) {
        final StringBuilderWriter writer = new StringBuilderWriter();
        try {
            this.toSerializable(event, (Writer)writer);
            return writer.toString();
        }
        catch (final IOException e) {
            AbstractJacksonLayout.LOGGER.error(e);
            return "";
        }
    }
    
    private static LogEvent convertMutableToLog4jEvent(final LogEvent event) {
        return event.toImmutable();
    }
    
    protected Object wrapLogEvent(final LogEvent event) {
        if (this.additionalFields.length > 0) {
            final Map<String, String> additionalFieldsMap = this.resolveAdditionalFields(event);
            return new AbstractJacksonLayout.LogEventWithAdditionalFields((Object)event, (Map)additionalFieldsMap);
        }
        if (event instanceof Message) {
            return new AbstractJacksonLayout.ReadOnlyLogEventWrapper(event);
        }
        return event;
    }
    
    private Map<String, String> resolveAdditionalFields(final LogEvent logEvent) {
        final Map<String, String> additionalFieldsMap = new LinkedHashMap<String, String>(this.additionalFields.length);
        final StrSubstitutor strSubstitutor = this.configuration.getStrSubstitutor();
        for (final AbstractJacksonLayout.ResolvableKeyValuePair pair : this.additionalFields) {
            if (pair.valueNeedsLookup) {
                additionalFieldsMap.put(pair.key, strSubstitutor.replace(logEvent, pair.value));
            }
            else {
                additionalFieldsMap.put(pair.key, pair.value);
            }
        }
        return additionalFieldsMap;
    }
    
    public void toSerializable(final LogEvent event, final Writer writer) throws JsonGenerationException, JsonMappingException, IOException {
        this.objectWriter.writeValue(writer, this.wrapLogEvent(convertMutableToLog4jEvent(event)));
        writer.write(this.eol);
        if (this.includeNullDelimiter) {
            writer.write(0);
        }
        this.markEvent();
    }
}
