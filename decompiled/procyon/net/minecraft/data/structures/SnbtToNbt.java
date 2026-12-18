// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.structures;

import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletionStage;
import java.io.IOException;
import com.google.common.hash.HashCode;
import java.io.BufferedReader;
import net.minecraft.nbt.NbtIo;
import java.io.OutputStream;
import com.google.common.hash.HashingOutputStream;
import com.google.common.hash.Hashing;
import java.io.ByteArrayOutputStream;
import net.minecraft.nbt.NbtUtils;
import java.io.Reader;
import org.apache.commons.io.IOUtils;
import java.util.stream.Stream;
import net.minecraft.util.Util;
import java.nio.file.Files;
import java.nio.file.FileVisitOption;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import java.util.Iterator;
import net.minecraft.nbt.CompoundTag;
import com.google.common.collect.Lists;
import java.util.List;
import java.nio.file.Path;
import net.minecraft.data.PackOutput;
import org.slf4j.Logger;
import net.minecraft.data.DataProvider;

public class SnbtToNbt implements DataProvider
{
    private static final Logger LOGGER;
    private final PackOutput output;
    private final Iterable<Path> inputFolders;
    private final List<Filter> filters;
    
    public SnbtToNbt(final PackOutput output, final Iterable<Path> inputFolders) {
        this.filters = (List<Filter>)Lists.newArrayList();
        this.output = output;
        this.inputFolders = inputFolders;
    }
    
    public SnbtToNbt addFilter(final Filter filter) {
        this.filters.add(filter);
        return this;
    }
    
    private CompoundTag applyFilters(final String fileName, final CompoundTag tag) {
        CompoundTag compoundTag = tag;
        for (final Filter filter : this.filters) {
            compoundTag = filter.apply(fileName, compoundTag);
        }
        return compoundTag;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        final Path outputFolder = this.output.getOutputFolder();
        final List<CompletableFuture<?>> list = (List<CompletableFuture<?>>)Lists.newArrayList();
        for (final Path path : this.inputFolders) {
            list.add(CompletableFuture.supplyAsync(() -> {
                try {
                    CompletableFuture var5x;
                    try (final Stream<Path> stream = Files.walk(path, new FileVisitOption[0])) {
                        var5x = CompletableFuture.allOf((CompletableFuture<?>[])stream.filter(path1 -> path1.toString().endsWith(".snbt")).map(path1 -> CompletableFuture.runAsync(() -> {
                            final TaskResult structure = this.readStructure(path1, this.getName(path, path1));
                            this.storeStructureIfChanged(output, structure, outputFolder);
                            return;
                        }, Util.backgroundExecutor().forName("SnbtToNbt"))).toArray(CompletableFuture[]::new));
                    }
                    return var5x;
                }
                catch (final Exception var9) {
                    throw new RuntimeException("Failed to read structure input directory, aborting", var9);
                }
            }, Util.backgroundExecutor().forName("SnbtToNbt")).thenCompose(completableFuture -> completableFuture));
        }
        return Util.sequenceFailFast((List<? extends CompletableFuture<?>>)list);
    }
    
    @Override
    public final String getName() {
        return "SNBT -> NBT";
    }
    
    private String getName(final Path inputFolder, final Path filePath) {
        final String string = inputFolder.relativize(filePath).toString().replaceAll("\\\\", "/");
        return string.substring(0, string.length() - ".snbt".length());
    }
    
    private TaskResult readStructure(final Path filePath, final String fileName) {
        try {
            TaskResult var10;
            try (final BufferedReader bufferedReader = Files.newBufferedReader(filePath)) {
                final String string = IOUtils.toString(bufferedReader);
                final CompoundTag compoundTag = this.applyFilters(fileName, NbtUtils.snbtToStructure(string));
                final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                final HashingOutputStream hashingOutputStream = new HashingOutputStream(Hashing.sha1(), (OutputStream)byteArrayOutputStream);
                NbtIo.writeCompressed(compoundTag, (OutputStream)hashingOutputStream);
                final byte[] bytes = byteArrayOutputStream.toByteArray();
                final HashCode hashCode = hashingOutputStream.hash();
                var10 = new TaskResult(fileName, bytes, hashCode);
            }
            return var10;
        }
        catch (final Throwable var11) {
            throw new StructureConversionException(filePath, var11);
        }
    }
    
    private void storeStructureIfChanged(final CachedOutput output, final TaskResult taskResult, final Path directoryPath) {
        final Path path = directoryPath.resolve(taskResult.name + ".nbt");
        try {
            output.writeIfNeeded(path, taskResult.payload, taskResult.hash);
        }
        catch (final IOException var6) {
            SnbtToNbt.LOGGER.error("Couldn't write structure {} at {}", taskResult.name, path, var6);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    static class StructureConversionException extends RuntimeException
    {
        public StructureConversionException(final Path path, final Throwable cause) {
            super(path.toAbsolutePath().toString(), cause);
        }
    }
    
    record TaskResult(String name, byte[] payload, HashCode hash) {}
    
    @FunctionalInterface
    public interface Filter
    {
        CompoundTag apply(final String p0, final CompoundTag p1);
    }
}
