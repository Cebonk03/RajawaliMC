package io.sentry;

import io.sentry.exception.SentryEnvelopeException;
import io.sentry.protocol.SentryTransaction;
import io.sentry.util.Objects;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.concurrent.Callable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class SentryEnvelopeItem {
   private static final Charset UTF_8 = Charset.forName("UTF-8");
   private final SentryEnvelopeItemHeader header;
   @Nullable
   private final Callable<byte[]> dataFactory;
   @Nullable
   private byte[] data;

   SentryEnvelopeItem(@NotNull SentryEnvelopeItemHeader header, byte[] data) {
      this.header = Objects.requireNonNull(header, "SentryEnvelopeItemHeader is required.");
      this.data = data;
      this.dataFactory = null;
   }

   SentryEnvelopeItem(@NotNull SentryEnvelopeItemHeader header, @Nullable Callable<byte[]> dataFactory) {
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
   public static SentryEnvelopeItem fromSession(@NotNull ISerializer serializer, @NotNull Session session) throws IOException {
      Objects.requireNonNull(serializer, "ISerializer is required.");
      Objects.requireNonNull(session, "Session is required.");
      SentryEnvelopeItem.CachedItem cachedItem = new SentryEnvelopeItem.CachedItem(() -> {
         ByteArrayOutputStream stream = new ByteArrayOutputStream();

         byte[] var4;
         try {
            Writer writer = new BufferedWriter(new OutputStreamWriter(stream, UTF_8));

            try {
               serializer.serialize(session, writer);
               var4 = stream.toByteArray();
            } catch (Throwable var8) {
               try {
                  writer.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }

               throw var8;
            }

            writer.close();
         } catch (Throwable var9) {
            try {
               stream.close();
            } catch (Throwable var6) {
               var9.addSuppressed(var6);
            }

            throw var9;
         }

         stream.close();
         return var4;
      });
      SentryEnvelopeItemHeader itemHeader = new SentryEnvelopeItemHeader(SentryItemType.Session, () -> cachedItem.getBytes().length, "application/json", null);
      return new SentryEnvelopeItem(itemHeader, () -> cachedItem.getBytes());
   }

   @Nullable
   public SentryEvent getEvent(@NotNull ISerializer serializer) throws Exception {
      if (this.header != null && this.header.getType() == SentryItemType.Event) {
         Reader eventReader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(this.getData()), UTF_8));

         SentryEvent var3;
         try {
            var3 = serializer.deserialize(eventReader, SentryEvent.class);
         } catch (Throwable var6) {
            try {
               eventReader.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }

            throw var6;
         }

         eventReader.close();
         return var3;
      } else {
         return null;
      }
   }

   @NotNull
   public static SentryEnvelopeItem fromEvent(@NotNull ISerializer serializer, @NotNull SentryBaseEvent event) throws IOException {
      Objects.requireNonNull(serializer, "ISerializer is required.");
      Objects.requireNonNull(event, "SentryEvent is required.");
      SentryEnvelopeItem.CachedItem cachedItem = new SentryEnvelopeItem.CachedItem(() -> {
         ByteArrayOutputStream stream = new ByteArrayOutputStream();

         byte[] var4;
         try {
            Writer writer = new BufferedWriter(new OutputStreamWriter(stream, UTF_8));

            try {
               serializer.serialize(event, writer);
               var4 = stream.toByteArray();
            } catch (Throwable var8) {
               try {
                  writer.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }

               throw var8;
            }

            writer.close();
         } catch (Throwable var9) {
            try {
               stream.close();
            } catch (Throwable var6) {
               var9.addSuppressed(var6);
            }

            throw var9;
         }

         stream.close();
         return var4;
      });
      SentryEnvelopeItemHeader itemHeader = new SentryEnvelopeItemHeader(
         SentryItemType.resolve(event), () -> cachedItem.getBytes().length, "application/json", null
      );
      return new SentryEnvelopeItem(itemHeader, () -> cachedItem.getBytes());
   }

   @Nullable
   public SentryTransaction getTransaction(@NotNull ISerializer serializer) throws Exception {
      if (this.header != null && this.header.getType() == SentryItemType.Transaction) {
         Reader eventReader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(this.getData()), UTF_8));

         SentryTransaction var3;
         try {
            var3 = serializer.deserialize(eventReader, SentryTransaction.class);
         } catch (Throwable var6) {
            try {
               eventReader.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }

            throw var6;
         }

         eventReader.close();
         return var3;
      } else {
         return null;
      }
   }

   public static SentryEnvelopeItem fromUserFeedback(@NotNull ISerializer serializer, @NotNull UserFeedback userFeedback) {
      Objects.requireNonNull(serializer, "ISerializer is required.");
      Objects.requireNonNull(userFeedback, "UserFeedback is required.");
      SentryEnvelopeItem.CachedItem cachedItem = new SentryEnvelopeItem.CachedItem(() -> {
         ByteArrayOutputStream stream = new ByteArrayOutputStream();

         byte[] var4;
         try {
            Writer writer = new BufferedWriter(new OutputStreamWriter(stream, UTF_8));

            try {
               serializer.serialize(userFeedback, writer);
               var4 = stream.toByteArray();
            } catch (Throwable var8) {
               try {
                  writer.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }

               throw var8;
            }

            writer.close();
         } catch (Throwable var9) {
            try {
               stream.close();
            } catch (Throwable var6) {
               var9.addSuppressed(var6);
            }

            throw var9;
         }

         stream.close();
         return var4;
      });
      SentryEnvelopeItemHeader itemHeader = new SentryEnvelopeItemHeader(
         SentryItemType.UserFeedback, () -> cachedItem.getBytes().length, "application/json", null
      );
      return new SentryEnvelopeItem(itemHeader, () -> cachedItem.getBytes());
   }

   public static SentryEnvelopeItem fromAttachment(@NotNull Attachment attachment, long maxAttachmentSize) {
      SentryEnvelopeItem.CachedItem cachedItem = new SentryEnvelopeItem.CachedItem(
         () -> {
            if (attachment.getBytes() != null) {
               if (attachment.getBytes().length > maxAttachmentSize) {
                  throw new SentryEnvelopeException(
                     String.format(
                        "Dropping attachment with filename '%s', because the size of the passed bytes with %d bytes is bigger than the maximum allowed attachment size of %d bytes.",
                        attachment.getFilename(),
                        attachment.getBytes().length,
                        maxAttachmentSize
                     )
                  );
               } else {
                  return attachment.getBytes();
               }
            } else {
               if (attachment.getPathname() == null) {
                  throw new SentryEnvelopeException(
                     String.format("Couldn't attach the attachment %s.\nPlease check that either bytes or a path is set.", attachment.getFilename())
                  );
               }

               try {
                  File file = new File(attachment.getPathname());
                  if (!file.isFile()) {
                     throw new SentryEnvelopeException(
                        String.format("Reading the attachment %s failed, because the file located at the path is not a file.", attachment.getPathname())
                     );
                  }

                  if (!file.canRead()) {
                     throw new SentryEnvelopeException(
                        String.format("Reading the attachment %s failed, because can't read the file.", attachment.getPathname())
                     );
                  }

                  if (file.length() > maxAttachmentSize) {
                     throw new SentryEnvelopeException(
                        String.format(
                           "Dropping attachment, because the size of the it located at '%s' with %d bytes is bigger than the maximum allowed attachment size of %d bytes.",
                           attachment.getPathname(),
                           file.length(),
                           maxAttachmentSize
                        )
                     );
                  }

                  FileInputStream fileInputStream = new FileInputStream(attachment.getPathname());

                  byte[] var10;
                  try {
                     BufferedInputStream inputStream = new BufferedInputStream(fileInputStream);

                     try {
                        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

                        try {
                           byte[] bytes = new byte[1024];
                           int offset = 0;

                           int length;
                           while ((length = inputStream.read(bytes)) != -1) {
                              outputStream.write(bytes, offset, length);
                           }

                           var10 = outputStream.toByteArray();
                        } catch (Throwable var14) {
                           try {
                              outputStream.close();
                           } catch (Throwable var13) {
                              var14.addSuppressed(var13);
                           }

                           throw var14;
                        }

                        outputStream.close();
                     } catch (Throwable var15) {
                        try {
                           inputStream.close();
                        } catch (Throwable var12) {
                           var15.addSuppressed(var12);
                        }

                        throw var15;
                     }

                     inputStream.close();
                  } catch (Throwable var16) {
                     try {
                        fileInputStream.close();
                     } catch (Throwable var11) {
                        var16.addSuppressed(var11);
                     }

                     throw var16;
                  }

                  fileInputStream.close();
                  return var10;
               } catch (IOException | SecurityException exception) {
                  throw new SentryEnvelopeException(String.format("Reading the attachment %s failed.", attachment.getPathname()));
               }
            }
         }
      );
      SentryEnvelopeItemHeader itemHeader = new SentryEnvelopeItemHeader(
         SentryItemType.Attachment, () -> cachedItem.getBytes().length, attachment.getContentType(), attachment.getFilename(), attachment.getAttachmentType()
      );
      return new SentryEnvelopeItem(itemHeader, () -> cachedItem.getBytes());
   }

   private static class CachedItem {
      @Nullable
      private byte[] bytes;
      @Nullable
      private final Callable<byte[]> dataFactory;

      public CachedItem(@Nullable Callable<byte[]> dataFactory) {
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
      private static byte[] orEmptyArray(@Nullable byte[] bytes) {
         return bytes != null ? bytes : new byte[0];
      }
   }
}
