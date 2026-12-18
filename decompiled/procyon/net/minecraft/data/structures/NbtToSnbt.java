// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.structures;

import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletionStage;
import java.nio.charset.StandardCharsets;
import java.io.OutputStream;
import com.google.common.hash.HashingOutputStream;
import com.google.common.hash.Hashing;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.util.FastBufferedInputStream;
import java.nio.file.OpenOption;
import java.util.stream.Stream;
import java.util.Iterator;
import java.util.List;
import java.io.IOException;
import java.util.concurrent.Executor;
import net.minecraft.util.Util;
import java.nio.file.Files;
import java.nio.file.FileVisitOption;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import java.util.Collection;
import net.minecraft.data.PackOutput;
import java.nio.file.Path;
import org.slf4j.Logger;
import net.minecraft.data.DataProvider;

public class NbtToSnbt implements DataProvider
{
    private static final Logger LOGGER;
    private final Iterable<Path> inputFolders;
    private final PackOutput output;
    
    public NbtToSnbt(final PackOutput output, final Collection<Path> inputFolders) {
        this.inputFolders = inputFolders;
        this.output = output;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        final Path outputFolder = this.output.getOutputFolder();
        final List<CompletableFuture<?>> list = new ArrayList<CompletableFuture<?>>();
        for (final Path path : this.inputFolders) {
            list.add(CompletableFuture.supplyAsync(() -> {
                try {
                    CompletableFuture var4;
                    try (final Stream<Path> stream = Files.walk(path, new FileVisitOption[0])) {
                        var4 = CompletableFuture.allOf((CompletableFuture<?>[])stream.filter(path1 -> path1.toString().endsWith(".nbt")).map(path1 -> CompletableFuture.runAsync(() -> convertStructure(output, path1, getName(path, path1), outputFolder), Util.ioPool())).toArray(CompletableFuture[]::new));
                    }
                    return var4;
                }
                catch (final IOException var5) {
                    NbtToSnbt.LOGGER.error("Failed to read structure input directory", var5);
                    return CompletableFuture.completedFuture((Object)null);
                }
            }, Util.backgroundExecutor().forName("NbtToSnbt")).thenCompose(completableFuture -> completableFuture));
        }
        return CompletableFuture.allOf((CompletableFuture<?>[])list.toArray(CompletableFuture[]::new));
    }
    
    @Override
    public final String getName() {
        return "NBT -> SNBT";
    }
    
    private static String getName(final Path inputFolder, final Path nbtPath) {
        final String string = inputFolder.relativize(nbtPath).toString().replaceAll("\\\\", "/");
        return string.substring(0, string.length() - ".nbt".length());
    }
    
    public static Path convertStructure(final CachedOutput output, final Path nbtPath, final String name, final Path directoryPath) {
        try {
            final InputStream inputStream = Files.newInputStream(nbtPath, new OpenOption[0]);
            Path var7;
            try {
                final InputStream inputStream2 = new FastBufferedInputStream(inputStream);
                try {
                    final Path path = directoryPath.resolve(name + ".snbt");
                    writeSnbt(output, path, NbtUtils.structureToSnbt(NbtIo.readCompressed(inputStream2, NbtAccounter.unlimitedHeap())));
                    NbtToSnbt.LOGGER.info("Converted {} from NBT to SNBT", name);
                    var7 = path;
                    inputStream2.close();
                }
                catch (final Throwable t) {
                    try {
                        inputStream2.close();
                    }
                    catch (final Throwable exception) {
                        t.addSuppressed(exception);
                    }
                    throw t;
                }
                if (inputStream != null) {
                    inputStream.close();
                }
            }
            catch (final Throwable t2) {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    }
                    catch (final Throwable exception2) {
                        t2.addSuppressed(exception2);
                    }
                }
                throw t2;
            }
            return var7;
        }
        catch (final IOException var8) {
            NbtToSnbt.LOGGER.error("Couldn't convert {} from NBT to SNBT at {}", name, nbtPath, var8);
            return null;
        }
    }
    
    public static void writeSnbt(final CachedOutput output, final Path path, final String contents) throws IOException {
        final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        final HashingOutputStream hashingOutputStream = new HashingOutputStream(Hashing.sha1(), (OutputStream)byteArrayOutputStream);
        hashingOutputStream.write(contents.getBytes(StandardCharsets.UTF_8));
        hashingOutputStream.write(10);
        output.writeIfNeeded(path, byteArrayOutputStream.toByteArray(), hashingOutputStream.hash());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
