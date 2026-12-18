// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.pluginremap;

import java.nio.file.attribute.FileAttribute;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.io.IOException;
import java.nio.file.Path;
import java.io.PrintWriter;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import java.util.function.Consumer;

@DefaultQualifier(NonNull.class)
final class DebugLogger implements Consumer<String>, AutoCloseable
{
    private final PrintWriter writer;
    
    DebugLogger(final Path logFile) {
        try {
            this.writer = createWriter(logFile);
        }
        catch (final IOException ex) {
            throw new RuntimeException("Failed to initialize DebugLogger for file '" + String.valueOf(logFile), (Throwable)ex);
        }
    }
    
    @Override
    public void accept(final String line) {
        this.useWriter(writer -> writer.println(line));
    }
    
    @Override
    public void close() {
        this.useWriter(PrintWriter::close);
    }
    
    private void useWriter(final Consumer<PrintWriter> op) {
        final PrintWriter writer = this.writer;
        if (writer != null) {
            op.accept(writer);
        }
    }
    
    Consumer<String> debug() {
        return line -> this.accept("[debug]: " + line);
    }
    
    static DebugLogger forOutputFile(final Path outputFile) {
        return new DebugLogger(outputFile.resolveSibling(String.valueOf(outputFile.getFileName()) + ".log"));
    }
    
    private static PrintWriter createWriter(final Path logFile) throws IOException {
        if (!PluginRemapper.DEBUG_LOGGING) {
            return null;
        }
        if (!Files.exists(logFile.getParent(), new LinkOption[0])) {
            Files.createDirectories(logFile.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
        }
        return new PrintWriter(logFile.toFile());
    }
}
