package org.eclipse.aether.internal.impl;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.io.FileProcessor;
import org.eclipse.aether.util.ChecksumUtils;
import org.eclipse.aether.util.FileUtils;
import org.eclipse.aether.util.FileUtils.CollocatedTempFile;

@Singleton
@Named
public class DefaultFileProcessor implements FileProcessor {
   @Override
   public boolean mkdirs(File directory) {
      if (directory == null) {
         return false;
      }

      if (directory.exists()) {
         return false;
      }

      if (directory.mkdir()) {
         return true;
      }

      File canonDir;
      try {
         canonDir = directory.getCanonicalFile();
      } catch (IOException e) {
         throw new UncheckedIOException(e);
      }

      File parentDir = canonDir.getParentFile();
      return parentDir != null && (this.mkdirs(parentDir) || parentDir.exists()) && canonDir.mkdir();
   }

   @Override
   public void write(File target, String data) throws IOException {
      FileUtils.writeFile(target.toPath(), p -> Files.write(p, data.getBytes(StandardCharsets.UTF_8)));
   }

   @Override
   public void write(File target, InputStream source) throws IOException {
      FileUtils.writeFile(target.toPath(), p -> Files.copy(source, p, StandardCopyOption.REPLACE_EXISTING));
   }

   @Override
   public void copy(File source, File target) throws IOException {
      this.copy(source, target, null);
   }

   @Override
   public long copy(File source, File target, FileProcessor.ProgressListener listener) throws IOException {
      InputStream in = new BufferedInputStream(Files.newInputStream(source.toPath()));

      long var9;
      try {
         CollocatedTempFile tempTarget = FileUtils.newTempFile(target.toPath());

         try {
            OutputStream out = new BufferedOutputStream(Files.newOutputStream(tempTarget.getPath()));

            try {
               long result = this.copy(out, in, listener);
               tempTarget.move();
               var9 = result;
            } catch (Throwable var14) {
               try {
                  out.close();
               } catch (Throwable var13) {
                  var14.addSuppressed(var13);
               }

               throw var14;
            }

            out.close();
         } catch (Throwable var15) {
            if (tempTarget != null) {
               try {
                  tempTarget.close();
               } catch (Throwable var12) {
                  var15.addSuppressed(var12);
               }
            }

            throw var15;
         }

         if (tempTarget != null) {
            tempTarget.close();
         }
      } catch (Throwable var16) {
         try {
            in.close();
         } catch (Throwable var11) {
            var16.addSuppressed(var11);
         }

         throw var16;
      }

      in.close();
      return var9;
   }

   private long copy(OutputStream os, InputStream is, FileProcessor.ProgressListener listener) throws IOException {
      long total = 0L;
      byte[] buffer = new byte[32768];

      while (true) {
         int bytes = is.read(buffer);
         if (bytes < 0) {
            return total;
         }

         os.write(buffer, 0, bytes);
         total += bytes;
         if (listener != null && bytes > 0) {
            try {
               listener.progressed(ByteBuffer.wrap(buffer, 0, bytes));
            } catch (Exception var9) {
            }
         }
      }
   }

   @Override
   public void move(File source, File target) throws IOException {
      if (!source.renameTo(target)) {
         this.copy(source, target);
         target.setLastModified(source.lastModified());
         source.delete();
      }
   }

   @Override
   public String readChecksum(File checksumFile) throws IOException {
      return ChecksumUtils.read(checksumFile);
   }

   @Override
   public void writeChecksum(File checksumFile, String checksum) throws IOException {
      this.write(checksumFile, checksum);
   }
}
