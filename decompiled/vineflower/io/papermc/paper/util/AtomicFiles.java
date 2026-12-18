package io.papermc.paper.util;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import org.spongepowered.configurate.util.CheckedConsumer;

public final class AtomicFiles {
   private AtomicFiles() {
   }

   public static void atomicWrite(Path path, CheckedConsumer<Path, IOException> op) throws IOException {
      Path tmp = tempFile(path);

      try {
         op.accept(tmp);
         atomicMove(tmp, path, true);
      } catch (IOException ex) {
         try {
            Files.deleteIfExists(tmp);
         } catch (IOException ex1) {
            ex.addSuppressed(ex1);
         }

         throw ex;
      }
   }

   private static Path tempFile(Path path) {
      return path.resolveSibling("." + System.nanoTime() + "-" + ThreadLocalRandom.current().nextInt() + "-" + path.getFileName().toString() + ".tmp");
   }

   public static void atomicMove(Path from, Path to, boolean replaceExisting) throws IOException {
      int maxRetries = 2;

      try {
         atomicMoveIfPossible(from, to, replaceExisting);
      } catch (AccessDeniedException var9) {
         AccessDeniedException ex = var9;
         int retries = 1;

         while (true) {
            try {
               Thread.sleep(10L * retries);
               atomicMoveIfPossible(from, to, replaceExisting);
               break;
            } catch (AccessDeniedException ex1) {
               ex.addSuppressed(ex1);
               if (retries == 2) {
                  throw ex;
               }

               retries++;
            } catch (InterruptedException interruptedException) {
               ex.addSuppressed(interruptedException);
               Thread.currentThread().interrupt();
               throw ex;
            }
         }
      }
   }

   private static void atomicMoveIfPossible(Path from, Path to, boolean replaceExisting) throws IOException {
      CopyOption[] options = replaceExisting
         ? new CopyOption[]{StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING}
         : new CopyOption[]{StandardCopyOption.ATOMIC_MOVE};

      try {
         Files.move(from, to, options);
      } catch (AtomicMoveNotSupportedException ex) {
         Files.move(from, to, replaceExisting ? new CopyOption[]{StandardCopyOption.REPLACE_EXISTING} : new CopyOption[0]);
      }
   }

   private static <T, X extends Throwable> Consumer<T> sneaky(CheckedConsumer<T, X> consumer) {
      return t -> {
         try {
            consumer.accept(t);
         } catch (Throwable thr) {
            rethrow(thr);
         }
      };
   }

   private static <X extends Throwable> RuntimeException rethrow(Throwable t) throws X {
      throw t;
   }
}
