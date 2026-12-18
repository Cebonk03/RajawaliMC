// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import java.util.function.Consumer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.nio.file.CopyOption;
import java.nio.file.AccessDeniedException;
import java.util.concurrent.ThreadLocalRandom;
import java.nio.file.Files;
import java.io.IOException;
import org.spongepowered.configurate.util.CheckedConsumer;
import java.nio.file.Path;

public final class AtomicFiles
{
    private AtomicFiles() {
    }
    
    public static void atomicWrite(final Path path, final CheckedConsumer<Path, IOException> op) throws IOException {
        final Path tmp = tempFile(path);
        try {
            op.accept((Object)tmp);
            atomicMove(tmp, path, true);
        }
        catch (final IOException ex) {
            try {
                Files.deleteIfExists(tmp);
            }
            catch (final IOException ex2) {
                ex.addSuppressed(ex2);
            }
            throw ex;
        }
    }
    
    private static Path tempFile(final Path path) {
        return path.resolveSibling("." + System.nanoTime() + "-" + ThreadLocalRandom.current().nextInt() + "-" + path.getFileName().toString() + ".tmp");
    }
    
    public static void atomicMove(final Path from, final Path to, final boolean replaceExisting) throws IOException {
        final int maxRetries = 2;
        try {
            atomicMoveIfPossible(from, to, replaceExisting);
        }
        catch (final AccessDeniedException ex) {
            int retries = 1;
            while (true) {
                try {
                    Thread.sleep(10L * retries);
                    atomicMoveIfPossible(from, to, replaceExisting);
                    break;
                }
                catch (final AccessDeniedException ex2) {
                    ex.addSuppressed(ex2);
                    if (retries == 2) {
                        throw ex;
                    }
                }
                catch (final InterruptedException interruptedException) {
                    ex.addSuppressed(interruptedException);
                    Thread.currentThread().interrupt();
                    throw ex;
                }
                ++retries;
            }
        }
    }
    
    private static void atomicMoveIfPossible(final Path from, final Path to, final boolean replaceExisting) throws IOException {
        final CopyOption[] options = replaceExisting ? new CopyOption[] { StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING } : new CopyOption[] { StandardCopyOption.ATOMIC_MOVE };
        try {
            Files.move(from, to, options);
        }
        catch (final AtomicMoveNotSupportedException ex) {
            Files.move(from, to, replaceExisting ? new CopyOption[] { StandardCopyOption.REPLACE_EXISTING } : new CopyOption[0]);
        }
    }
    
    private static <T, X extends Throwable> Consumer<T> sneaky(final CheckedConsumer<T, X> consumer) {
        return t -> {
            try {
                consumer.accept(t);
            }
            catch (final Throwable thr) {
                rethrow(thr);
            }
        };
    }
    
    private static <X extends Throwable> RuntimeException rethrow(final Throwable t) throws X, Throwable {
        throw t;
    }
}
