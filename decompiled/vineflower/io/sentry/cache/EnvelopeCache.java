package io.sentry.cache;

import io.sentry.DateUtils;
import io.sentry.SentryCrashLastRunState;
import io.sentry.SentryEnvelope;
import io.sentry.SentryEnvelopeItem;
import io.sentry.SentryItemType;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import io.sentry.Session;
import io.sentry.hints.DiskFlushNotification;
import io.sentry.hints.SessionEnd;
import io.sentry.hints.SessionStart;
import io.sentry.transport.NoOpEnvelopeCache;
import io.sentry.util.Objects;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class EnvelopeCache extends CacheStrategy implements IEnvelopeCache {
   public static final String SUFFIX_ENVELOPE_FILE = ".envelope";
   public static final String PREFIX_CURRENT_SESSION_FILE = "session";
   static final String SUFFIX_CURRENT_SESSION_FILE = ".json";
   public static final String CRASH_MARKER_FILE = "last_crash";
   public static final String NATIVE_CRASH_MARKER_FILE = ".sentry-native/last_crash";
   @NotNull
   private final Map<SentryEnvelope, String> fileNameMap = new WeakHashMap<>();

   @NotNull
   public static IEnvelopeCache create(@NotNull SentryOptions options) {
      String cacheDirPath = options.getCacheDirPath();
      int maxCacheItems = options.getMaxCacheItems();
      if (cacheDirPath == null) {
         options.getLogger().log(SentryLevel.WARNING, "maxCacheItems is null, returning NoOpEnvelopeCache");
         return NoOpEnvelopeCache.getInstance();
      } else {
         return new EnvelopeCache(options, cacheDirPath, maxCacheItems);
      }
   }

   private EnvelopeCache(@NotNull SentryOptions options, @NotNull String cacheDirPath, int maxCacheItems) {
      super(options, cacheDirPath, maxCacheItems);
   }

   @Override
   public void store(@NotNull SentryEnvelope envelope, @Nullable Object hint) {
      Objects.requireNonNull(envelope, "Envelope is required.");
      this.rotateCacheIfNeeded(this.allEnvelopeFiles());
      File currentSessionFile = this.getCurrentSessionFile();
      if (hint instanceof SessionEnd && !currentSessionFile.delete()) {
         this.options.getLogger().log(SentryLevel.WARNING, "Current envelope doesn't exist.");
      }

      if (hint instanceof SessionStart) {
         boolean crashedLastRun = false;
         if (currentSessionFile.exists()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Current session is not ended, we'd need to end it.");

            try {
               Reader reader = new BufferedReader(new InputStreamReader(new FileInputStream(currentSessionFile), UTF_8));

               try {
                  Session session = this.serializer.deserialize(reader, Session.class);
                  if (session == null) {
                     this.options.getLogger().log(SentryLevel.ERROR, "Stream from path %s resulted in a null envelope.", currentSessionFile.getAbsolutePath());
                  } else {
                     File crashMarkerFile = new File(this.options.getCacheDirPath(), ".sentry-native/last_crash");
                     Date timestamp = null;
                     if (crashMarkerFile.exists()) {
                        this.options.getLogger().log(SentryLevel.INFO, "Crash marker file exists, last Session is gonna be Crashed.");
                        timestamp = this.getTimestampFromCrashMarkerFile(crashMarkerFile);
                        crashedLastRun = true;
                        if (!crashMarkerFile.delete()) {
                           this.options.getLogger().log(SentryLevel.ERROR, "Failed to delete the crash marker file. %s.", crashMarkerFile.getAbsolutePath());
                        }

                        session.update(Session.State.Crashed, null, true);
                     }

                     session.end(timestamp);
                     SentryEnvelope fromSession = SentryEnvelope.from(this.serializer, session, this.options.getSdkVersion());
                     File fileFromSession = this.getEnvelopeFile(fromSession);
                     this.writeEnvelopeToDisk(fileFromSession, fromSession);
                  }
               } catch (Throwable var12) {
                  try {
                     reader.close();
                  } catch (Throwable var11) {
                     var12.addSuppressed(var11);
                  }

                  throw var12;
               }

               reader.close();
            } catch (Exception e) {
               this.options.getLogger().log(SentryLevel.ERROR, "Error processing session.", e);
            }

            if (!currentSessionFile.delete()) {
               this.options.getLogger().log(SentryLevel.WARNING, "Failed to delete the current session file.");
            }
         }

         this.updateCurrentSession(currentSessionFile, envelope);
         if (!crashedLastRun) {
            File javaCrashMarkerFile = new File(this.options.getCacheDirPath(), "last_crash");
            if (javaCrashMarkerFile.exists()) {
               this.options.getLogger().log(SentryLevel.INFO, "Crash marker file exists, crashedLastRun will return true.");
               crashedLastRun = true;
               if (!javaCrashMarkerFile.delete()) {
                  this.options.getLogger().log(SentryLevel.ERROR, "Failed to delete the crash marker file. %s.", javaCrashMarkerFile.getAbsolutePath());
               }
            }
         }

         SentryCrashLastRunState.getInstance().setCrashedLastRun(crashedLastRun);
      }

      File envelopeFile = this.getEnvelopeFile(envelope);
      if (envelopeFile.exists()) {
         this.options
            .getLogger()
            .log(SentryLevel.WARNING, "Not adding Envelope to offline storage because it already exists: %s", envelopeFile.getAbsolutePath());
      } else {
         this.options.getLogger().log(SentryLevel.DEBUG, "Adding Envelope to offline storage: %s", envelopeFile.getAbsolutePath());
         this.writeEnvelopeToDisk(envelopeFile, envelope);
         if (hint instanceof DiskFlushNotification) {
            this.writeCrashMarkerFile();
         }
      }
   }

   private void writeCrashMarkerFile() {
      File crashMarkerFile = new File(this.options.getCacheDirPath(), "last_crash");

      try {
         OutputStream outputStream = new FileOutputStream(crashMarkerFile);

         try {
            String timestamp = DateUtils.getTimestamp(DateUtils.getCurrentDateTime());
            outputStream.write(timestamp.getBytes(UTF_8));
            outputStream.flush();
         } catch (Throwable var6) {
            try {
               outputStream.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }

            throw var6;
         }

         outputStream.close();
      } catch (Exception e) {
         this.options.getLogger().log(SentryLevel.ERROR, "Error writing the crash marker file to the disk", e);
      }
   }

   @Nullable
   private Date getTimestampFromCrashMarkerFile(@NotNull File markerFile) {
      try {
         BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(markerFile), UTF_8));

         Date var4;
         try {
            String timestamp = reader.readLine();
            this.options.getLogger().log(SentryLevel.DEBUG, "Crash marker file has %s timestamp.", timestamp);
            var4 = DateUtils.getDateTime(timestamp);
         } catch (Throwable var6) {
            try {
               reader.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }

            throw var6;
         }

         reader.close();
         return var4;
      } catch (IOException e) {
         this.options.getLogger().log(SentryLevel.ERROR, "Error reading the crash marker file.", e);
      } catch (IllegalArgumentException e) {
         this.options.getLogger().log(SentryLevel.ERROR, e, "Error converting the crash timestamp.");
      }

      return null;
   }

   private void updateCurrentSession(@NotNull File currentSessionFile, @NotNull SentryEnvelope envelope) {
      Iterable<SentryEnvelopeItem> items = envelope.getItems();
      if (items.iterator().hasNext()) {
         SentryEnvelopeItem item = items.iterator().next();
         if (SentryItemType.Session.equals(item.getHeader().getType())) {
            try {
               Reader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(item.getData()), UTF_8));

               try {
                  Session session = this.serializer.deserialize(reader, Session.class);
                  if (session == null) {
                     this.options.getLogger().log(SentryLevel.ERROR, "Item of type %s returned null by the parser.", item.getHeader().getType());
                  } else {
                     this.writeSessionToDisk(currentSessionFile, session);
                  }
               } catch (Throwable var9) {
                  try {
                     reader.close();
                  } catch (Throwable var8) {
                     var9.addSuppressed(var8);
                  }

                  throw var9;
               }

               reader.close();
            } catch (Exception e) {
               this.options.getLogger().log(SentryLevel.ERROR, "Item failed to process.", e);
            }
         } else {
            this.options.getLogger().log(SentryLevel.INFO, "Current envelope has a different envelope type %s", item.getHeader().getType());
         }
      } else {
         this.options.getLogger().log(SentryLevel.INFO, "Current envelope %s is empty", currentSessionFile.getAbsolutePath());
      }
   }

   private void writeEnvelopeToDisk(@NotNull File file, @NotNull SentryEnvelope envelope) {
      if (file.exists()) {
         this.options.getLogger().log(SentryLevel.DEBUG, "Overwriting envelope to offline storage: %s", file.getAbsolutePath());
         if (!file.delete()) {
            this.options.getLogger().log(SentryLevel.ERROR, "Failed to delete: %s", file.getAbsolutePath());
         }
      }

      try {
         OutputStream outputStream = new FileOutputStream(file);

         try {
            this.serializer.serialize(envelope, outputStream);
         } catch (Throwable var7) {
            try {
               outputStream.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }

            throw var7;
         }

         outputStream.close();
      } catch (Exception e) {
         this.options.getLogger().log(SentryLevel.ERROR, e, "Error writing Envelope %s to offline storage", file.getAbsolutePath());
      }
   }

   private void writeSessionToDisk(@NotNull File file, @NotNull Session session) {
      if (file.exists()) {
         this.options.getLogger().log(SentryLevel.DEBUG, "Overwriting session to offline storage: %s", session.getSessionId());
         if (!file.delete()) {
            this.options.getLogger().log(SentryLevel.ERROR, "Failed to delete: %s", file.getAbsolutePath());
         }
      }

      try {
         OutputStream outputStream = new FileOutputStream(file);

         try {
            Writer writer = new BufferedWriter(new OutputStreamWriter(outputStream, UTF_8));

            try {
               this.serializer.serialize(session, writer);
            } catch (Throwable var9) {
               try {
                  writer.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }

               throw var9;
            }

            writer.close();
         } catch (Throwable var10) {
            try {
               outputStream.close();
            } catch (Throwable var7) {
               var10.addSuppressed(var7);
            }

            throw var10;
         }

         outputStream.close();
      } catch (Exception e) {
         this.options.getLogger().log(SentryLevel.ERROR, e, "Error writing Session to offline storage: %s", session.getSessionId());
      }
   }

   @Override
   public void discard(@NotNull SentryEnvelope envelope) {
      Objects.requireNonNull(envelope, "Envelope is required.");
      File envelopeFile = this.getEnvelopeFile(envelope);
      if (envelopeFile.exists()) {
         this.options.getLogger().log(SentryLevel.DEBUG, "Discarding envelope from cache: %s", envelopeFile.getAbsolutePath());
         if (!envelopeFile.delete()) {
            this.options.getLogger().log(SentryLevel.ERROR, "Failed to delete envelope: %s", envelopeFile.getAbsolutePath());
         }
      } else {
         this.options.getLogger().log(SentryLevel.DEBUG, "Envelope was not cached: %s", envelopeFile.getAbsolutePath());
      }
   }

   @NotNull
   private synchronized File getEnvelopeFile(@NotNull SentryEnvelope envelope) {
      String fileName;
      if (this.fileNameMap.containsKey(envelope)) {
         fileName = this.fileNameMap.get(envelope);
      } else {
         if (envelope.getHeader().getEventId() != null) {
            fileName = envelope.getHeader().getEventId().toString();
         } else {
            fileName = UUID.randomUUID().toString();
         }

         fileName = fileName + ".envelope";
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
      File[] allCachedEnvelopes = this.allEnvelopeFiles();
      List<SentryEnvelope> ret = new ArrayList<>(allCachedEnvelopes.length);

      for (File file : allCachedEnvelopes) {
         try {
            InputStream is = new BufferedInputStream(new FileInputStream(file));

            try {
               ret.add(this.serializer.deserializeEnvelope(is));
            } catch (Throwable var11) {
               try {
                  is.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }

               throw var11;
            }

            is.close();
         } catch (FileNotFoundException e) {
            this.options
               .getLogger()
               .log(SentryLevel.DEBUG, "Envelope file '%s' disappeared while converting all cached files to envelopes.", file.getAbsolutePath());
         } catch (IOException e) {
            this.options.getLogger().log(SentryLevel.ERROR, String.format("Error while reading cached envelope from file %s", file.getAbsolutePath()), e);
         }
      }

      return ret.iterator();
   }

   @NotNull
   private File[] allEnvelopeFiles() {
      if (this.isDirectoryValid()) {
         File[] files = this.directory.listFiles((__, fileName) -> fileName.endsWith(".envelope"));
         if (files != null) {
            return files;
         }
      }

      return new File[0];
   }
}
