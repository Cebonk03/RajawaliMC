package org.eclipse.aether.internal.impl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;
import javax.inject.Named;
import javax.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
@Named
public final class DefaultTrackingFileManager implements TrackingFileManager {
   private static final Logger LOGGER = LoggerFactory.getLogger(DefaultTrackingFileManager.class);

   @Override
   public Properties read(File file) {
      if (Files.isReadable(file.toPath())) {
         synchronized (this.getMutex(file)) {
            Properties var6;
            try {
               FileInputStream stream = new FileInputStream(file);

               try {
                  FileLock unused = this.fileLock(stream.getChannel(), Math.max(1L, file.length()), true);

                  try {
                     Properties props = new Properties();
                     props.load(stream);
                     var6 = props;
                  } catch (Throwable var10) {
                     if (unused != null) {
                        try {
                           unused.close();
                        } catch (Throwable var9) {
                           var10.addSuppressed(var9);
                        }
                     }

                     throw var10;
                  }

                  if (unused != null) {
                     unused.close();
                  }
               } catch (Throwable var11) {
                  try {
                     stream.close();
                  } catch (Throwable var8) {
                     var11.addSuppressed(var8);
                  }

                  throw var11;
               }

               stream.close();
            } catch (IOException e) {
               LOGGER.warn("Failed to read tracking file '{}'", file, e);
               throw new UncheckedIOException(e);
            }

            return var6;
         }
      } else {
         return null;
      }
   }

   @Override
   public Properties update(File file, Map<String, String> updates) {
      Properties props = new Properties();

      try {
         Files.createDirectories(file.getParentFile().toPath());
      } catch (IOException e) {
         LOGGER.warn("Failed to create tracking file parent '{}'", file, e);
         throw new UncheckedIOException(e);
      }

      synchronized (this.getMutex(file)) {
         try {
            RandomAccessFile raf = new RandomAccessFile(file, "rw");

            try {
               FileLock unused = this.fileLock(raf.getChannel(), Math.max(1L, raf.length()), false);

               try {
                  if (raf.length() > 0L) {
                     byte[] buffer = new byte[(int)raf.length()];
                     raf.readFully(buffer);
                     props.load(new ByteArrayInputStream(buffer));
                  }

                  for (Entry<String, String> update : updates.entrySet()) {
                     if (update.getValue() == null) {
                        props.remove(update.getKey());
                     } else {
                        props.setProperty(update.getKey(), update.getValue());
                     }
                  }

                  LOGGER.debug("Writing tracking file '{}'", file);
                  ByteArrayOutputStream stream = new ByteArrayOutputStream(2048);
                  props.store(stream, "NOTE: This is a Maven Resolver internal implementation file, its format can be changed without prior notice.");
                  raf.seek(0L);
                  raf.write(stream.toByteArray());
                  raf.setLength(raf.getFilePointer());
               } catch (Throwable var13) {
                  if (unused != null) {
                     try {
                        unused.close();
                     } catch (Throwable var11) {
                        var13.addSuppressed(var11);
                     }
                  }

                  throw var13;
               }

               if (unused != null) {
                  unused.close();
               }
            } catch (Throwable var14) {
               try {
                  raf.close();
               } catch (Throwable var10) {
                  var14.addSuppressed(var10);
               }

               throw var14;
            }

            raf.close();
         } catch (IOException e) {
            LOGGER.warn("Failed to write tracking file '{}'", file, e);
            throw new UncheckedIOException(e);
         }

         return props;
      }
   }

   private Object getMutex(File file) {
      try {
         return file.getCanonicalPath().intern();
      } catch (IOException e) {
         LOGGER.warn("Failed to canonicalize path {}", file, e);
         return file.getAbsolutePath().intern();
      }
   }

   private FileLock fileLock(FileChannel channel, long size, boolean shared) throws IOException {
      FileLock lock = null;

      for (int attempts = 8; attempts >= 0; attempts--) {
         try {
            lock = channel.lock(0L, size, shared);
            break;
         } catch (OverlappingFileLockException e) {
            if (attempts <= 0) {
               throw new IOException(e);
            }

            try {
               Thread.sleep(50L);
            } catch (InterruptedException e1) {
               Thread.currentThread().interrupt();
            }
         }
      }

      if (lock == null) {
         throw new IOException("Could not lock file");
      } else {
         return lock;
      }
   }
}
