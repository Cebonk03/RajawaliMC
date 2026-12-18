// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.Nullable;
import io.sentry.util.StringUtils;
import java.util.UUID;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.util.Date;
import java.util.Locale;
import com.google.gson.stream.JsonWriter;
import io.sentry.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;
import com.google.gson.TypeAdapter;

@ApiStatus.Internal
public final class SessionAdapter extends TypeAdapter<Session>
{
    @NotNull
    private final SentryOptions options;
    
    public SessionAdapter(@NotNull final SentryOptions options) {
        this.options = Objects.requireNonNull(options, "The SentryOptions is required.");
    }
    
    @Override
    public void write(final JsonWriter writer, final Session value) throws IOException {
        if (value == null) {
            writer.nullValue();
            return;
        }
        writer.beginObject();
        if (value.getSessionId() != null) {
            writer.name("sid").value(value.getSessionId().toString());
        }
        if (value.getDistinctId() != null) {
            writer.name("did").value(value.getDistinctId());
        }
        if (value.getInit() != null) {
            writer.name("init").value(value.getInit());
        }
        final Date started = value.getStarted();
        if (started != null) {
            writer.name("started").value(DateUtils.getTimestamp(started));
        }
        final Session.State status = value.getStatus();
        if (status != null) {
            writer.name("status").value(status.name().toLowerCase(Locale.ROOT));
        }
        if (value.getSequence() != null) {
            writer.name("seq").value(value.getSequence());
        }
        final int errorCount = value.errorCount();
        if (errorCount > 0) {
            writer.name("errors").value(errorCount);
        }
        if (value.getDuration() != null) {
            writer.name("duration").value(value.getDuration());
        }
        if (value.getTimestamp() != null) {
            writer.name("timestamp").value(DateUtils.getTimestamp(value.getTimestamp()));
        }
        boolean hasInitAttrs = false;
        hasInitAttrs = this.initAttrs(writer, hasInitAttrs);
        writer.name("release").value(value.getRelease());
        if (value.getEnvironment() != null) {
            hasInitAttrs = this.initAttrs(writer, hasInitAttrs);
            writer.name("environment").value(value.getEnvironment());
        }
        if (value.getIpAddress() != null) {
            hasInitAttrs = this.initAttrs(writer, hasInitAttrs);
            writer.name("ip_address").value(value.getIpAddress());
        }
        if (value.getUserAgent() != null) {
            hasInitAttrs = this.initAttrs(writer, hasInitAttrs);
            writer.name("user_agent").value(value.getUserAgent());
        }
        if (hasInitAttrs) {
            writer.endObject();
        }
        writer.endObject();
    }
    
    private boolean initAttrs(final JsonWriter writer, final boolean hasInitAtts) throws IOException {
        if (!hasInitAtts) {
            writer.name("attrs").beginObject();
        }
        return true;
    }
    
    @Nullable
    @Override
    public Session read(final JsonReader reader) throws IOException {
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull();
            return null;
        }
        UUID sid = null;
        String did = null;
        Boolean init = null;
        Date started = null;
        Session.State status = null;
        int errors = 0;
        Long seq = null;
        Double duration = null;
        Date timestamp = null;
        String release = null;
        String environment = null;
        String ipAddress = null;
        String userAgent = null;
        reader.beginObject();
        while (reader.hasNext()) {
            final String nextName = reader.nextName();
            switch (nextName) {
                case "sid": {
                    String sidStr = null;
                    try {
                        sidStr = reader.nextString();
                        sid = UUID.fromString(sidStr);
                    }
                    catch (final IllegalArgumentException e) {
                        this.options.getLogger().log(SentryLevel.ERROR, "%s sid is not valid.", sidStr);
                    }
                    continue;
                }
                case "did": {
                    did = reader.nextString();
                    continue;
                }
                case "init": {
                    init = reader.nextBoolean();
                    continue;
                }
                case "started": {
                    started = this.converTimeStamp(reader.nextString(), "started");
                    continue;
                }
                case "status": {
                    String statusStr = null;
                    try {
                        statusStr = StringUtils.capitalize(reader.nextString());
                        if (statusStr == null) {
                            continue;
                        }
                        status = Session.State.valueOf(statusStr);
                    }
                    catch (final IllegalArgumentException e2) {
                        this.options.getLogger().log(SentryLevel.ERROR, "%s status is not valid.", statusStr);
                    }
                    continue;
                }
                case "errors": {
                    errors = reader.nextInt();
                    continue;
                }
                case "seq": {
                    seq = reader.nextLong();
                    continue;
                }
                case "duration": {
                    duration = reader.nextDouble();
                    continue;
                }
                case "timestamp": {
                    timestamp = this.converTimeStamp(reader.nextString(), "timestamp");
                    continue;
                }
                case "attrs": {
                    reader.beginObject();
                    while (reader.hasNext()) {
                        final String nextName2 = reader.nextName();
                        switch (nextName2) {
                            case "release": {
                                release = reader.nextString();
                                continue;
                            }
                            case "environment": {
                                environment = reader.nextString();
                                continue;
                            }
                            case "ip_address": {
                                ipAddress = reader.nextString();
                                continue;
                            }
                            case "user_agent": {
                                userAgent = reader.nextString();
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
        reader.endObject();
        if (status == null || started == null || release == null || release.isEmpty()) {
            this.options.getLogger().log(SentryLevel.ERROR, "Session is gonna be dropped due to invalid fields.", new Object[0]);
            return null;
        }
        return new Session(status, started, timestamp, errors, did, sid, init, seq, duration, ipAddress, userAgent, environment, release);
    }
    
    @Nullable
    private Date converTimeStamp(@NotNull final String timestamp, @NotNull final String field) {
        try {
            return DateUtils.getDateTime(timestamp);
        }
        catch (final IllegalArgumentException e) {
            this.options.getLogger().log(SentryLevel.ERROR, e, "Error converting session (%s) field.", field);
            return null;
        }
    }
}
