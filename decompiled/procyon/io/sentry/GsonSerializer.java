// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Iterator;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.io.BufferedOutputStream;
import java.io.OutputStream;
import java.io.Writer;
import java.io.IOException;
import java.io.InputStream;
import org.jetbrains.annotations.Nullable;
import java.io.Reader;
import io.sentry.adapters.MapAdapter;
import java.util.Map;
import io.sentry.adapters.CollectionAdapter;
import java.util.Collection;
import io.sentry.adapters.SpanStatusSerializerAdapter;
import io.sentry.adapters.SpanStatusDeserializerAdapter;
import io.sentry.adapters.SpanIdSerializerAdapter;
import io.sentry.adapters.SpanIdDeserializerAdapter;
import io.sentry.adapters.ContextsSerializerAdapter;
import io.sentry.adapters.ContextsDeserializerAdapter;
import io.sentry.protocol.Contexts;
import io.sentry.adapters.SentryLevelDeserializerAdapter;
import io.sentry.adapters.SentryLevelSerializerAdapter;
import io.sentry.adapters.OrientationDeserializerAdapter;
import io.sentry.adapters.OrientationSerializerAdapter;
import io.sentry.protocol.Device;
import io.sentry.adapters.TimeZoneDeserializerAdapter;
import io.sentry.adapters.TimeZoneSerializerAdapter;
import java.util.TimeZone;
import io.sentry.adapters.DateDeserializerAdapter;
import io.sentry.adapters.DateSerializerAdapter;
import java.util.Date;
import io.sentry.adapters.SentryIdDeserializerAdapter;
import java.lang.reflect.Type;
import io.sentry.adapters.SentryIdSerializerAdapter;
import io.sentry.protocol.SentryId;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.GsonBuilder;
import io.sentry.util.Objects;
import com.google.gson.Gson;
import org.jetbrains.annotations.NotNull;
import java.nio.charset.Charset;

public final class GsonSerializer implements ISerializer
{
    private static final Charset UTF_8;
    @NotNull
    private final SentryOptions options;
    @NotNull
    private final Gson gson;
    
    public GsonSerializer(@NotNull final SentryOptions options) {
        this.options = Objects.requireNonNull(options, "The SentryOptions object is required.");
        this.gson = this.provideGson();
    }
    
    @NotNull
    private Gson provideGson() {
        return new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).registerTypeAdapter(SentryId.class, new SentryIdSerializerAdapter(this.options)).registerTypeAdapter(SentryId.class, new SentryIdDeserializerAdapter(this.options)).registerTypeAdapter(Date.class, new DateSerializerAdapter(this.options)).registerTypeAdapter(Date.class, new DateDeserializerAdapter(this.options)).registerTypeAdapter(TimeZone.class, new TimeZoneSerializerAdapter(this.options)).registerTypeAdapter(TimeZone.class, new TimeZoneDeserializerAdapter(this.options)).registerTypeAdapter(Device.DeviceOrientation.class, new OrientationSerializerAdapter(this.options)).registerTypeAdapter(Device.DeviceOrientation.class, new OrientationDeserializerAdapter(this.options)).registerTypeAdapter(SentryLevel.class, new SentryLevelSerializerAdapter(this.options)).registerTypeAdapter(SentryLevel.class, new SentryLevelDeserializerAdapter(this.options)).registerTypeAdapter(Contexts.class, new ContextsDeserializerAdapter(this.options)).registerTypeAdapter(Contexts.class, new ContextsSerializerAdapter(this.options)).registerTypeAdapterFactory(UnknownPropertiesTypeAdapterFactory.get()).registerTypeAdapter(SentryEnvelopeHeader.class, new SentryEnvelopeHeaderAdapter()).registerTypeAdapter(SentryEnvelopeItemHeader.class, new SentryEnvelopeItemHeaderAdapter()).registerTypeAdapter(Session.class, new SessionAdapter(this.options)).registerTypeAdapter(SpanId.class, new SpanIdDeserializerAdapter(this.options)).registerTypeAdapter(SpanId.class, new SpanIdSerializerAdapter(this.options)).registerTypeAdapter(SpanStatus.class, new SpanStatusDeserializerAdapter(this.options)).registerTypeAdapter(SpanStatus.class, new SpanStatusSerializerAdapter(this.options)).registerTypeHierarchyAdapter(Collection.class, new CollectionAdapter()).registerTypeHierarchyAdapter(Map.class, new MapAdapter()).disableHtmlEscaping().create();
    }
    
    @Nullable
    @Override
    public <T> T deserialize(@NotNull final Reader reader, @NotNull final Class<T> clazz) {
        Objects.requireNonNull(reader, "The Reader object is required.");
        Objects.requireNonNull(clazz, "The Class type is required.");
        return this.gson.fromJson(reader, clazz);
    }
    
    @Nullable
    @Override
    public SentryEnvelope deserializeEnvelope(@NotNull final InputStream inputStream) {
        Objects.requireNonNull(inputStream, "The InputStream object is required.");
        try {
            return this.options.getEnvelopeReader().read(inputStream);
        }
        catch (final IOException e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error deserializing envelope.", e);
            return null;
        }
    }
    
    @Override
    public <T> void serialize(@NotNull final T entity, @NotNull final Writer writer) throws IOException {
        Objects.requireNonNull(entity, "The entity is required.");
        Objects.requireNonNull(writer, "The Writer object is required.");
        if (this.options.getLogger().isEnabled(SentryLevel.DEBUG)) {
            this.options.getLogger().log(SentryLevel.DEBUG, "Serializing object: %s", this.gson.toJson(entity));
        }
        this.gson.toJson(entity, entity.getClass(), writer);
        writer.flush();
    }
    
    @Override
    public void serialize(@NotNull final SentryEnvelope envelope, @NotNull final OutputStream outputStream) throws Exception {
        Objects.requireNonNull(envelope, "The SentryEnvelope object is required.");
        Objects.requireNonNull(outputStream, "The Stream object is required.");
        try (final BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(outputStream);
             final Writer writer = new BufferedWriter(new OutputStreamWriter(bufferedOutputStream, GsonSerializer.UTF_8))) {
            this.gson.toJson(envelope.getHeader(), SentryEnvelopeHeader.class, writer);
            writer.write("\n");
            for (final SentryEnvelopeItem item : envelope.getItems()) {
                try {
                    final byte[] data = item.getData();
                    this.gson.toJson(item.getHeader(), SentryEnvelopeItemHeader.class, writer);
                    writer.write("\n");
                    writer.flush();
                    outputStream.write(data);
                    writer.write("\n");
                }
                catch (final Exception exception) {
                    this.options.getLogger().log(SentryLevel.ERROR, "Failed to create envelope item. Dropping it.", exception);
                }
            }
            writer.flush();
        }
    }
    
    @NotNull
    @Override
    public String serialize(@NotNull final Map<String, Object> data) throws Exception {
        Objects.requireNonNull(data, "The SentryEnvelope object is required.");
        return this.gson.toJson(data);
    }
    
    static {
        UTF_8 = Charset.forName("UTF-8");
    }
}
