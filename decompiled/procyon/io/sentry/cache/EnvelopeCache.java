// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.cache;

import java.util.List;
import java.io.FileNotFoundException;
import java.io.BufferedInputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import java.io.Writer;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.io.ByteArrayInputStream;
import io.sentry.SentryItemType;
import io.sentry.SentryEnvelopeItem;
import java.io.IOException;
import java.io.OutputStream;
import io.sentry.DateUtils;
import java.io.FileOutputStream;
import java.util.Date;
import io.sentry.hints.DiskFlushNotification;
import io.sentry.SentryCrashLastRunState;
import java.io.File;
import io.sentry.Session;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.FileInputStream;
import io.sentry.hints.SessionStart;
import io.sentry.hints.SessionEnd;
import io.sentry.util.Objects;
import org.jetbrains.annotations.Nullable;
import java.util.WeakHashMap;
import io.sentry.transport.NoOpEnvelopeCache;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryEnvelope;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class EnvelopeCache extends CacheStrategy implements IEnvelopeCache
{
    public static final String SUFFIX_ENVELOPE_FILE = ".envelope";
    public static final String PREFIX_CURRENT_SESSION_FILE = "session";
    static final String SUFFIX_CURRENT_SESSION_FILE = ".json";
    public static final String CRASH_MARKER_FILE = "last_crash";
    public static final String NATIVE_CRASH_MARKER_FILE = ".sentry-native/last_crash";
    @NotNull
    private final Map<SentryEnvelope, String> fileNameMap;
    
    @NotNull
    public static IEnvelopeCache create(@NotNull final SentryOptions options) {
        final String cacheDirPath = options.getCacheDirPath();
        final int maxCacheItems = options.getMaxCacheItems();
        if (cacheDirPath == null) {
            options.getLogger().log(SentryLevel.WARNING, "maxCacheItems is null, returning NoOpEnvelopeCache", new Object[0]);
            return NoOpEnvelopeCache.getInstance();
        }
        return new EnvelopeCache(options, cacheDirPath, maxCacheItems);
    }
    
    private EnvelopeCache(@NotNull final SentryOptions options, @NotNull final String cacheDirPath, final int maxCacheItems) {
        super(options, cacheDirPath, maxCacheItems);
        this.fileNameMap = new WeakHashMap<SentryEnvelope, String>();
    }
    
    @Override
    public void store(@NotNull final SentryEnvelope envelope, @Nullable final Object hint) {
        Objects.requireNonNull(envelope, "Envelope is required.");
        this.rotateCacheIfNeeded(this.allEnvelopeFiles());
        final File currentSessionFile = this.getCurrentSessionFile();
        if (hint instanceof SessionEnd && !currentSessionFile.delete()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Current envelope doesn't exist.", new Object[0]);
        }
        if (hint instanceof SessionStart) {
            boolean crashedLastRun = false;
            if (currentSessionFile.exists()) {
                this.options.getLogger().log(SentryLevel.WARNING, "Current session is not ended, we'd need to end it.", new Object[0]);
                try (final Reader reader = new BufferedReader(new InputStreamReader(new FileInputStream(currentSessionFile), EnvelopeCache.UTF_8))) {
                    final Session session = this.serializer.deserialize(reader, Session.class);
                    if (session == null) {
                        this.options.getLogger().log(SentryLevel.ERROR, "Stream from path %s resulted in a null envelope.", currentSessionFile.getAbsolutePath());
                    }
                    else {
                        final File crashMarkerFile = new File(this.options.getCacheDirPath(), ".sentry-native/last_crash");
                        Date timestamp = null;
                        if (crashMarkerFile.exists()) {
                            this.options.getLogger().log(SentryLevel.INFO, "Crash marker file exists, last Session is gonna be Crashed.", new Object[0]);
                            timestamp = this.getTimestampFromCrashMarkerFile(crashMarkerFile);
                            crashedLastRun = true;
                            if (!crashMarkerFile.delete()) {
                                this.options.getLogger().log(SentryLevel.ERROR, "Failed to delete the crash marker file. %s.", crashMarkerFile.getAbsolutePath());
                            }
                            session.update(Session.State.Crashed, null, true);
                        }
                        session.end(timestamp);
                        final SentryEnvelope fromSession = SentryEnvelope.from(this.serializer, session, this.options.getSdkVersion());
                        final File fileFromSession = this.getEnvelopeFile(fromSession);
                        this.writeEnvelopeToDisk(fileFromSession, fromSession);
                    }
                }
                catch (final Exception e) {
                    this.options.getLogger().log(SentryLevel.ERROR, "Error processing session.", e);
                }
                if (!currentSessionFile.delete()) {
                    this.options.getLogger().log(SentryLevel.WARNING, "Failed to delete the current session file.", new Object[0]);
                }
            }
            this.updateCurrentSession(currentSessionFile, envelope);
            if (!crashedLastRun) {
                final File javaCrashMarkerFile = new File(this.options.getCacheDirPath(), "last_crash");
                if (javaCrashMarkerFile.exists()) {
                    this.options.getLogger().log(SentryLevel.INFO, "Crash marker file exists, crashedLastRun will return true.", new Object[0]);
                    crashedLastRun = true;
                    if (!javaCrashMarkerFile.delete()) {
                        this.options.getLogger().log(SentryLevel.ERROR, "Failed to delete the crash marker file. %s.", javaCrashMarkerFile.getAbsolutePath());
                    }
                }
            }
            SentryCrashLastRunState.getInstance().setCrashedLastRun(crashedLastRun);
        }
        final File envelopeFile = this.getEnvelopeFile(envelope);
        if (envelopeFile.exists()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Not adding Envelope to offline storage because it already exists: %s", envelopeFile.getAbsolutePath());
            return;
        }
        this.options.getLogger().log(SentryLevel.DEBUG, "Adding Envelope to offline storage: %s", envelopeFile.getAbsolutePath());
        this.writeEnvelopeToDisk(envelopeFile, envelope);
        if (hint instanceof DiskFlushNotification) {
            this.writeCrashMarkerFile();
        }
    }
    
    private void writeCrashMarkerFile() {
        final File crashMarkerFile = new File(this.options.getCacheDirPath(), "last_crash");
        try (final OutputStream outputStream = new FileOutputStream(crashMarkerFile)) {
            final String timestamp = DateUtils.getTimestamp(DateUtils.getCurrentDateTime());
            outputStream.write(timestamp.getBytes(EnvelopeCache.UTF_8));
            outputStream.flush();
        }
        catch (final Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error writing the crash marker file to the disk", e);
        }
    }
    
    @Nullable
    private Date getTimestampFromCrashMarkerFile(@NotNull final File markerFile) {
        try (final BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(markerFile), EnvelopeCache.UTF_8))) {
            final String timestamp = reader.readLine();
            this.options.getLogger().log(SentryLevel.DEBUG, "Crash marker file has %s timestamp.", timestamp);
            return DateUtils.getDateTime(timestamp);
        }
        catch (final IOException e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error reading the crash marker file.", e);
        }
        catch (final IllegalArgumentException e2) {
            this.options.getLogger().log(SentryLevel.ERROR, e2, "Error converting the crash timestamp.", new Object[0]);
        }
        return null;
    }
    
    private void updateCurrentSession(@NotNull final File currentSessionFile, @NotNull final SentryEnvelope envelope) {
        final Iterable<SentryEnvelopeItem> items = envelope.getItems();
        if (items.iterator().hasNext()) {
            final SentryEnvelopeItem item = items.iterator().next();
            if (SentryItemType.Session.equals(item.getHeader().getType())) {
                try (final Reader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(item.getData()), EnvelopeCache.UTF_8))) {
                    final Session session = this.serializer.deserialize(reader, Session.class);
                    if (session == null) {
                        this.options.getLogger().log(SentryLevel.ERROR, "Item of type %s returned null by the parser.", item.getHeader().getType());
                    }
                    else {
                        this.writeSessionToDisk(currentSessionFile, session);
                    }
                }
                catch (final Exception e) {
                    this.options.getLogger().log(SentryLevel.ERROR, "Item failed to process.", e);
                }
            }
            else {
                this.options.getLogger().log(SentryLevel.INFO, "Current envelope has a different envelope type %s", item.getHeader().getType());
            }
        }
        else {
            this.options.getLogger().log(SentryLevel.INFO, "Current envelope %s is empty", currentSessionFile.getAbsolutePath());
        }
    }
    
    private void writeEnvelopeToDisk(@NotNull final File file, @NotNull final SentryEnvelope envelope) {
        if (file.exists()) {
            this.options.getLogger().log(SentryLevel.DEBUG, "Overwriting envelope to offline storage: %s", file.getAbsolutePath());
            if (!file.delete()) {
                this.options.getLogger().log(SentryLevel.ERROR, "Failed to delete: %s", file.getAbsolutePath());
            }
        }
        try (final OutputStream outputStream = new FileOutputStream(file)) {
            this.serializer.serialize(envelope, outputStream);
        }
        catch (final Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, e, "Error writing Envelope %s to offline storage", file.getAbsolutePath());
        }
    }
    
    private void writeSessionToDisk(@NotNull final File file, @NotNull final Session session) {
        if (file.exists()) {
            this.options.getLogger().log(SentryLevel.DEBUG, "Overwriting session to offline storage: %s", session.getSessionId());
            if (!file.delete()) {
                this.options.getLogger().log(SentryLevel.ERROR, "Failed to delete: %s", file.getAbsolutePath());
            }
        }
        try (final OutputStream outputStream = new FileOutputStream(file);
             final Writer writer = new BufferedWriter(new OutputStreamWriter(outputStream, EnvelopeCache.UTF_8))) {
            this.serializer.serialize(session, writer);
        }
        catch (final Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, e, "Error writing Session to offline storage: %s", session.getSessionId());
        }
    }
    
    @Override
    public void discard(@NotNull final SentryEnvelope envelope) {
        Objects.requireNonNull(envelope, "Envelope is required.");
        final File envelopeFile = this.getEnvelopeFile(envelope);
        if (envelopeFile.exists()) {
            this.options.getLogger().log(SentryLevel.DEBUG, "Discarding envelope from cache: %s", envelopeFile.getAbsolutePath());
            if (!envelopeFile.delete()) {
                this.options.getLogger().log(SentryLevel.ERROR, "Failed to delete envelope: %s", envelopeFile.getAbsolutePath());
            }
        }
        else {
            this.options.getLogger().log(SentryLevel.DEBUG, "Envelope was not cached: %s", envelopeFile.getAbsolutePath());
        }
    }
    
    @NotNull
    private synchronized File getEnvelopeFile(@NotNull final SentryEnvelope envelope) {
        String fileName;
        if (this.fileNameMap.containsKey(envelope)) {
            fileName = this.fileNameMap.get(envelope);
        }
        else {
            if (envelope.getHeader().getEventId() != null) {
                fileName = envelope.getHeader().getEventId().toString();
            }
            else {
                fileName = UUID.randomUUID().toString();
            }
            fileName += ".envelope";
            this.fileNameMap.put(envelope, fileName);
        }
        return new File(this.directory.getAbsolutePath(), fileName);
    }
    
    @NotNull
    private File getCurrentSessionFile() {
        return new File(this.directory.getAbsolutePath(), "session.json");
    }
    
    @NotNull
    @Override
    public Iterator<SentryEnvelope> iterator() {
        final File[] allCachedEnvelopes = this.allEnvelopeFiles();
        final List<SentryEnvelope> ret = new ArrayList<SentryEnvelope>(allCachedEnvelopes.length);
        for (final File file : allCachedEnvelopes) {
            try (final InputStream is = new BufferedInputStream(new FileInputStream(file))) {
                ret.add(this.serializer.deserializeEnvelope(is));
            }
            catch (final FileNotFoundException e) {
                this.options.getLogger().log(SentryLevel.DEBUG, "Envelope file '%s' disappeared while converting all cached files to envelopes.", file.getAbsolutePath());
            }
            catch (final IOException e2) {
                this.options.getLogger().log(SentryLevel.ERROR, String.format("Error while reading cached envelope from file %s", file.getAbsolutePath()), e2);
            }
        }
        return ret.iterator();
    }
    
    @NotNull
    private File[] allEnvelopeFiles() {
        if (this.isDirectoryValid()) {
            final File[] files = this.directory.listFiles((__, fileName) -> fileName.endsWith(".envelope"));
            if (files != null) {
                return files;
            }
        }
        return new File[0];
    }
}
