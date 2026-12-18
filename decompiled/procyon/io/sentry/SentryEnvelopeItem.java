// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.File;
import io.sentry.exception.SentryEnvelopeException;
import io.sentry.protocol.SentryTransaction;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.Writer;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import io.sentry.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.concurrent.Callable;
import java.nio.charset.Charset;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class SentryEnvelopeItem
{
    private static final Charset UTF_8;
    private final SentryEnvelopeItemHeader header;
    @Nullable
    private final Callable<byte[]> dataFactory;
    @Nullable
    private byte[] data;
    
    SentryEnvelopeItem(@NotNull final SentryEnvelopeItemHeader header, final byte[] data) {
        this.header = Objects.requireNonNull(header, "SentryEnvelopeItemHeader is required.");
        this.data = data;
        this.dataFactory = null;
    }
    
    SentryEnvelopeItem(@NotNull final SentryEnvelopeItemHeader header, @Nullable final Callable<byte[]> dataFactory) {
        this.header = Objects.requireNonNull(header, "SentryEnvelopeItemHeader is required.");
        this.dataFactory = Objects.requireNonNull(dataFactory, "DataFactory is required.");
        this.data = null;
    }
    
    @NotNull
    public byte[] getData() throws Exception {
        if (this.data == null && this.dataFactory != null) {
            this.data = this.dataFactory.call();
        }
        return this.data;
    }
    
    @NotNull
    public SentryEnvelopeItemHeader getHeader() {
        return this.header;
    }
    
    @NotNull
    public static SentryEnvelopeItem fromSession(@NotNull final ISerializer serializer, @NotNull final Session session) throws IOException {
        Objects.requireNonNull(serializer, "ISerializer is required.");
        Objects.requireNonNull(session, "Session is required.");
        final CachedItem cachedItem = new CachedItem(() -> {
            try (final ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
                new BufferedWriter(new OutputStreamWriter(stream, SentryEnvelopeItem.UTF_8));
                final BufferedWriter bufferedWriter;
                try (final Writer writer = bufferedWriter) {
                    serializer.serialize(session, writer);
                    stream.toByteArray();
                    return;
                }
            }
        });
        final SentryEnvelopeItemHeader itemHeader = new SentryEnvelopeItemHeader(SentryItemType.Session, () -> cachedItem.getBytes().length, "application/json", null);
        return new SentryEnvelopeItem(itemHeader, () -> cachedItem.getBytes());
    }
    
    @Nullable
    public SentryEvent getEvent(@NotNull final ISerializer serializer) throws Exception {
        if (this.header == null || this.header.getType() != SentryItemType.Event) {
            return null;
        }
        try (final Reader eventReader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(this.getData()), SentryEnvelopeItem.UTF_8))) {
            return serializer.deserialize(eventReader, SentryEvent.class);
        }
    }
    
    @NotNull
    public static SentryEnvelopeItem fromEvent(@NotNull final ISerializer serializer, @NotNull final SentryBaseEvent event) throws IOException {
        Objects.requireNonNull(serializer, "ISerializer is required.");
        Objects.requireNonNull(event, "SentryEvent is required.");
        final CachedItem cachedItem = new CachedItem(() -> {
            try (final ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
                new BufferedWriter(new OutputStreamWriter(stream, SentryEnvelopeItem.UTF_8));
                final BufferedWriter bufferedWriter;
                try (final Writer writer = bufferedWriter) {
                    serializer.serialize(event, writer);
                    stream.toByteArray();
                    return;
                }
            }
        });
        final SentryEnvelopeItemHeader itemHeader = new SentryEnvelopeItemHeader(SentryItemType.resolve(event), () -> cachedItem.getBytes().length, "application/json", null);
        return new SentryEnvelopeItem(itemHeader, () -> cachedItem.getBytes());
    }
    
    @Nullable
    public SentryTransaction getTransaction(@NotNull final ISerializer serializer) throws Exception {
        if (this.header == null || this.header.getType() != SentryItemType.Transaction) {
            return null;
        }
        try (final Reader eventReader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(this.getData()), SentryEnvelopeItem.UTF_8))) {
            return serializer.deserialize(eventReader, SentryTransaction.class);
        }
    }
    
    public static SentryEnvelopeItem fromUserFeedback(@NotNull final ISerializer serializer, @NotNull final UserFeedback userFeedback) {
        Objects.requireNonNull(serializer, "ISerializer is required.");
        Objects.requireNonNull(userFeedback, "UserFeedback is required.");
        final CachedItem cachedItem = new CachedItem(() -> {
            try (final ByteArrayOutputStream stream = new ByteArrayOutputStream()) {
                new BufferedWriter(new OutputStreamWriter(stream, SentryEnvelopeItem.UTF_8));
                final BufferedWriter bufferedWriter;
                try (final Writer writer = bufferedWriter) {
                    serializer.serialize(userFeedback, writer);
                    stream.toByteArray();
                    return;
                }
            }
        });
        final SentryEnvelopeItemHeader itemHeader = new SentryEnvelopeItemHeader(SentryItemType.UserFeedback, () -> cachedItem.getBytes().length, "application/json", null);
        return new SentryEnvelopeItem(itemHeader, () -> cachedItem.getBytes());
    }
    
    public static SentryEnvelopeItem fromAttachment(@NotNull final Attachment attachment, final long maxAttachmentSize) {
        final CachedItem cachedItem = new CachedItem(() -> {
            if (attachment.getBytes() != null) {
                if (attachment.getBytes().length > maxAttachmentSize) {
                    new SentryEnvelopeException(String.format("Dropping attachment with filename '%s', because the size of the passed bytes with %d bytes is bigger than the maximum allowed attachment size of %d bytes.", attachment.getFilename(), attachment.getBytes().length, maxAttachmentSize));
                    throw;
                }
                else {
                    return attachment.getBytes();
                }
            }
            else {
                if (attachment.getPathname() != null) {
                    try {
                        final File file = new File(attachment.getPathname());
                        if (!file.isFile()) {
                            new SentryEnvelopeException(String.format("Reading the attachment %s failed, because the file located at the path is not a file.", attachment.getPathname()));
                            throw;
                        }
                        else if (!file.canRead()) {
                            new SentryEnvelopeException(String.format("Reading the attachment %s failed, because can't read the file.", attachment.getPathname()));
                            throw;
                        }
                        else if (file.length() > maxAttachmentSize) {
                            new SentryEnvelopeException(String.format("Dropping attachment, because the size of the it located at '%s' with %d bytes is bigger than the maximum allowed attachment size of %d bytes.", attachment.getPathname(), file.length(), maxAttachmentSize));
                            throw;
                        }
                        else {
                            final FileInputStream fileInputStream = new FileInputStream(attachment.getPathname());
                            try (final BufferedInputStream inputStream = new BufferedInputStream(fileInputStream)) {
                                try (final ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                                    final byte[] bytes = new byte[1024];
                                    final int offset = 0;
                                    while (true) {
                                        final int length = inputStream.read(bytes);
                                        final Object o;
                                        if (o != -1) {
                                            outputStream.write(bytes, offset, length);
                                        }
                                        else {
                                            break;
                                        }
                                    }
                                    outputStream.toByteArray();
                                    return;
                                }
                                fileInputStream.close();
                            }
                            catch (final Throwable t3) {
                                try {
                                    fileInputStream.close();
                                }
                                catch (final Throwable exception4) {
                                    t3.addSuppressed(exception4);
                                }
                                throw t3;
                            }
                        }
                    }
                    catch (final IOException | SecurityException exception) {
                        new SentryEnvelopeException(String.format("Reading the attachment %s failed.", attachment.getPathname()));
                        throw;
                    }
                }
                new SentryEnvelopeException(String.format("Couldn't attach the attachment %s.\nPlease check that either bytes or a path is set.", attachment.getFilename()));
                throw;
            }
        });
        final SentryEnvelopeItemHeader itemHeader = new SentryEnvelopeItemHeader(SentryItemType.Attachment, () -> cachedItem.getBytes().length, attachment.getContentType(), attachment.getFilename(), attachment.getAttachmentType());
        return new SentryEnvelopeItem(itemHeader, () -> cachedItem.getBytes());
    }
    
    static {
        UTF_8 = Charset.forName("UTF-8");
    }
    
    private static class CachedItem
    {
        @Nullable
        private byte[] bytes;
        @Nullable
        private final Callable<byte[]> dataFactory;
        
        public CachedItem(@Nullable final Callable<byte[]> dataFactory) {
            this.dataFactory = dataFactory;
        }
        
        @NotNull
        public byte[] getBytes() throws Exception {
            if (this.bytes == null && this.dataFactory != null) {
                this.bytes = this.dataFactory.call();
            }
            return orEmptyArray(this.bytes);
        }
        
        @NotNull
        private static byte[] orEmptyArray(@Nullable final byte[] bytes) {
            return (bytes != null) ? bytes : new byte[0];
        }
    }
}
