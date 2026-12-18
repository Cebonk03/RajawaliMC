// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.Nullable;
import io.sentry.util.StringUtils;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.util.Locale;
import com.google.gson.stream.JsonWriter;
import org.jetbrains.annotations.ApiStatus;
import com.google.gson.TypeAdapter;

@ApiStatus.Internal
public final class SentryEnvelopeItemHeaderAdapter extends TypeAdapter<SentryEnvelopeItemHeader>
{
    @Override
    public void write(final JsonWriter writer, final SentryEnvelopeItemHeader value) throws IOException {
        if (value == null) {
            writer.nullValue();
            return;
        }
        writer.beginObject();
        if (value.getContentType() != null) {
            writer.name("content_type");
            writer.value(value.getContentType());
        }
        if (value.getFileName() != null) {
            writer.name("filename");
            writer.value(value.getFileName());
        }
        if (!SentryItemType.Unknown.equals(value.getType())) {
            writer.name("type");
            writer.value(value.getType().getItemType().toLowerCase(Locale.ROOT));
        }
        if (value.getAttachmentType() != null) {
            writer.name("attachment_type");
            writer.value(value.getAttachmentType());
        }
        writer.name("length");
        writer.value(value.getLength());
        writer.endObject();
    }
    
    @Nullable
    @Override
    public SentryEnvelopeItemHeader read(final JsonReader reader) throws IOException {
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull();
            return null;
        }
        String contentType = null;
        String fileName = null;
        SentryItemType type = SentryItemType.Unknown;
        int length = 0;
        String attachmentType = null;
        reader.beginObject();
        while (reader.hasNext()) {
            final String nextName = reader.nextName();
            switch (nextName) {
                case "content_type": {
                    contentType = reader.nextString();
                    continue;
                }
                case "filename": {
                    fileName = reader.nextString();
                    continue;
                }
                case "type": {
                    try {
                        final String nextString = reader.nextString();
                        if (nextString == null) {
                            continue;
                        }
                        if (nextString.equalsIgnoreCase("user_report")) {
                            type = SentryItemType.UserFeedback;
                        }
                        else {
                            final String capitalizedString = StringUtils.capitalize(nextString);
                            if (capitalizedString == null) {
                                continue;
                            }
                            type = SentryItemType.valueOf(capitalizedString);
                        }
                    }
                    catch (final IllegalArgumentException ex) {}
                    continue;
                }
                case "length": {
                    length = reader.nextInt();
                    continue;
                }
                case "attachment_type": {
                    attachmentType = reader.nextString();
                    continue;
                }
                default: {
                    reader.skipValue();
                    continue;
                }
            }
        }
        reader.endObject();
        return new SentryEnvelopeItemHeader(type, length, contentType, fileName, attachmentType);
    }
}
