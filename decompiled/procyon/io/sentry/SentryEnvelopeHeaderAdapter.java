// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.protocol.SentryId;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import io.sentry.protocol.SdkVersion;
import io.sentry.protocol.SentryPackage;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import com.google.gson.stream.JsonWriter;
import org.jetbrains.annotations.ApiStatus;
import com.google.gson.TypeAdapter;

@ApiStatus.Internal
public final class SentryEnvelopeHeaderAdapter extends TypeAdapter<SentryEnvelopeHeader>
{
    @Override
    public void write(@NotNull final JsonWriter writer, @Nullable final SentryEnvelopeHeader value) throws IOException {
        if (value == null) {
            writer.nullValue();
            return;
        }
        writer.beginObject();
        if (value.getEventId() != null) {
            writer.name("event_id");
            writer.value(value.getEventId().toString());
        }
        final SdkVersion sdkVersion = value.getSdkVersion();
        if (sdkVersion != null && this.hasValidSdkVersion(sdkVersion)) {
            writer.name("sdk").beginObject();
            writer.name("name").value(sdkVersion.getName());
            writer.name("version").value(sdkVersion.getVersion());
            final List<String> integrations = sdkVersion.getIntegrations();
            if (integrations != null) {
                writer.name("integrations").beginArray();
                for (final String integration : integrations) {
                    writer.value(integration);
                }
                writer.endArray();
            }
            final List<SentryPackage> packages = sdkVersion.getPackages();
            if (packages != null) {
                writer.name("packages").beginArray();
                for (final SentryPackage item : packages) {
                    writer.beginObject();
                    writer.name("name").value(item.getName());
                    writer.name("version").value(item.getVersion());
                    writer.endObject();
                }
                writer.endArray();
            }
            writer.endObject();
        }
        final TraceState trace = value.getTrace();
        if (trace != null) {
            writer.name("trace");
            writer.beginObject();
            writer.name("trace_id").value(trace.getTraceId().toString());
            writer.name("public_key").value(trace.getPublicKey());
            if (trace.getRelease() != null) {
                writer.name("release").value(trace.getRelease());
            }
            if (trace.getEnvironment() != null) {
                writer.name("environment").value(trace.getEnvironment());
            }
            if (trace.getTransaction() != null) {
                writer.name("transaction").value(trace.getTransaction());
            }
            if (trace.getUser() != null && (trace.getUser().getId() != null || trace.getUser().getSegment() != null)) {
                writer.name("user");
                writer.beginObject();
                if (trace.getUser().getId() != null) {
                    writer.name("id").value(trace.getUser().getId());
                }
                if (trace.getUser().getSegment() != null) {
                    writer.name("segment").value(trace.getUser().getSegment());
                }
                writer.endObject();
            }
            writer.endObject();
        }
        writer.endObject();
    }
    
    private boolean hasValidSdkVersion(@NotNull final SdkVersion sdkVersion) {
        return sdkVersion.getName() != null && !sdkVersion.getName().isEmpty() && sdkVersion.getVersion() != null && !sdkVersion.getVersion().isEmpty();
    }
    
    @Nullable
    @Override
    public SentryEnvelopeHeader read(@NotNull final JsonReader reader) throws IOException {
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull();
            return null;
        }
        SentryId eventId = null;
        SdkVersion sdkVersion = null;
        TraceState traceState = null;
        reader.beginObject();
        while (reader.hasNext()) {
            final String nextName = reader.nextName();
            switch (nextName) {
                case "event_id": {
                    eventId = new SentryId(reader.nextString());
                    continue;
                }
                case "sdk": {
                    reader.beginObject();
                    sdkVersion = new SdkVersion();
                    while (reader.hasNext()) {
                        final String nextName2 = reader.nextName();
                        switch (nextName2) {
                            case "name": {
                                sdkVersion.setName(reader.nextString());
                                continue;
                            }
                            case "version": {
                                sdkVersion.setVersion(reader.nextString());
                                continue;
                            }
                            case "integrations": {
                                reader.beginArray();
                                while (reader.hasNext()) {
                                    final String integration = reader.nextString();
                                    if (integration != null) {
                                        sdkVersion.addIntegration(integration);
                                    }
                                }
                                reader.endArray();
                                continue;
                            }
                            case "packages": {
                                reader.beginArray();
                                while (reader.hasNext()) {
                                    reader.beginObject();
                                    String name = null;
                                    String version = null;
                                    while (reader.hasNext()) {
                                        final String nextName3 = reader.nextName();
                                        switch (nextName3) {
                                            case "name": {
                                                name = reader.nextString();
                                                continue;
                                            }
                                            case "version": {
                                                version = reader.nextString();
                                                continue;
                                            }
                                            default: {
                                                reader.skipValue();
                                                continue;
                                            }
                                        }
                                    }
                                    if (name != null && version != null) {
                                        sdkVersion.addPackage(name, version);
                                    }
                                    reader.endObject();
                                }
                                reader.endArray();
                                continue;
                            }
                            default: {
                                reader.skipValue();
                                continue;
                            }
                        }
                    }
                    reader.endObject();
                    continue;
                }
                case "trace": {
                    reader.beginObject();
                    SentryId traceId = null;
                    String publicKey = null;
                    String release = null;
                    String environment = null;
                    String transaction = null;
                    String userId = null;
                    String segment = null;
                    while (reader.hasNext()) {
                        final String nextName4 = reader.nextName();
                        switch (nextName4) {
                            case "trace_id": {
                                traceId = new SentryId(reader.nextString());
                                continue;
                            }
                            case "public_key": {
                                publicKey = reader.nextString();
                                continue;
                            }
                            case "release": {
                                release = reader.nextString();
                                continue;
                            }
                            case "environment": {
                                environment = reader.nextString();
                                continue;
                            }
                            case "transaction": {
                                transaction = reader.nextString();
                                continue;
                            }
                            case "user": {
                                reader.beginObject();
                                while (reader.hasNext()) {
                                    final String nextName5 = reader.nextName();
                                    switch (nextName5) {
                                        case "id": {
                                            userId = reader.nextString();
                                            continue;
                                        }
                                        case "segment": {
                                            segment = reader.nextString();
                                            continue;
                                        }
                                        default: {
                                            reader.skipValue();
                                            continue;
                                        }
                                    }
                                }
                                reader.endObject();
                                continue;
                            }
                            default: {
                                reader.skipValue();
                                continue;
                            }
                        }
                    }
                    if (traceId != null && publicKey != null) {
                        traceState = new TraceState(traceId, publicKey, release, environment, (userId != null || segment != null) ? new TraceState.TraceStateUser(userId, segment) : null, transaction);
                    }
                    reader.endObject();
                    continue;
                }
                default: {
                    reader.skipValue();
                    continue;
                }
            }
        }
        reader.endObject();
        return new SentryEnvelopeHeader(eventId, sdkVersion, traceState);
    }
}
