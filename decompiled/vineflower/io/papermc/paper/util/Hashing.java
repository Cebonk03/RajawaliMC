package io.papermc.paper.util;

import com.google.common.hash.HashCode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import org.apache.commons.io.IOUtils;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class Hashing {
   private Hashing() {
   }

   public static String sha256(InputStream stream) {
      try (stream) {
         return com.google.common.hash.Hashing.sha256().hashBytes(IOUtils.toByteArray(stream)).toString().toUpperCase(Locale.ROOT);
      } catch (IOException ex) {
         throw new RuntimeException("Failed to take hash of InputStream", ex);
      }
   }

   public static String sha256(Path file) {
      if (!Files.isRegularFile(file)) {
         throw new IllegalArgumentException("'" + file + "' is not a regular file!");
      }

      HashCode hash;
      try {
         hash = com.google.common.io.Files.asByteSource(file.toFile()).hash(com.google.common.hash.Hashing.sha256());
      } catch (IOException ex) {
         throw new RuntimeException("Failed to take hash of file '" + file + "'", ex);
      }

      return hash.toString().toUpperCase(Locale.ROOT);
   }
}
