// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.io.UTFDataFormatException;
import net.minecraft.util.Util;
import net.minecraft.util.DelegateDataOutput;
import java.nio.file.StandardOpenOption;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import com.google.common.annotations.VisibleForTesting;
import org.spigotmc.LimitStream;
import io.netty.buffer.ByteBufInputStream;
import java.nio.file.LinkOption;
import java.io.DataOutput;
import java.io.DataInput;
import java.io.BufferedOutputStream;
import java.util.zip.GZIPOutputStream;
import java.io.DataOutputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.util.FastBufferedInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.OpenOption;

public class NbtIo
{
    private static final OpenOption[] SYNC_OUTPUT_OPTIONS;
    
    public static CompoundTag readCompressed(final Path path, final NbtAccounter accounter) throws IOException {
        CompoundTag var4;
        try (final InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);
             final InputStream inputStream2 = new FastBufferedInputStream(inputStream)) {
            var4 = readCompressed(inputStream2, accounter);
        }
        return var4;
    }
    
    private static DataInputStream createDecompressorStream(final InputStream zippedStream) throws IOException {
        return new DataInputStream(new FastBufferedInputStream(new GZIPInputStream(zippedStream)));
    }
    
    private static DataOutputStream createCompressorStream(final OutputStream outputStream) throws IOException {
        return new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(outputStream)));
    }
    
    public static CompoundTag readCompressed(final InputStream zippedStream, final NbtAccounter accounter) throws IOException {
        CompoundTag var3;
        try (final DataInputStream dataInputStream = createDecompressorStream(zippedStream)) {
            var3 = read(dataInputStream, accounter);
        }
        return var3;
    }
    
    public static void parseCompressed(final Path path, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
        try (final InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);
             final InputStream inputStream2 = new FastBufferedInputStream(inputStream)) {
            parseCompressed(inputStream2, visitor, accounter);
        }
    }
    
    public static void parseCompressed(final InputStream zippedStream, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
        try (final DataInputStream dataInputStream = createDecompressorStream(zippedStream)) {
            parse(dataInputStream, visitor, accounter);
        }
    }
    
    public static void writeCompressed(final CompoundTag tag, final Path path) throws IOException {
        try (final OutputStream outputStream = Files.newOutputStream(path, NbtIo.SYNC_OUTPUT_OPTIONS);
             final OutputStream outputStream2 = new BufferedOutputStream(outputStream)) {
            writeCompressed(tag, outputStream2);
        }
    }
    
    public static void writeCompressed(final CompoundTag tag, final OutputStream outputStream) throws IOException {
        try (final DataOutputStream dataOutputStream = createCompressorStream(outputStream)) {
            write(tag, dataOutputStream);
        }
    }
    
    public static void write(final CompoundTag tag, final Path path) throws IOException {
        try (final OutputStream outputStream = Files.newOutputStream(path, NbtIo.SYNC_OUTPUT_OPTIONS);
             final OutputStream outputStream2 = new BufferedOutputStream(outputStream);
             final DataOutputStream dataOutputStream = new DataOutputStream(outputStream2)) {
            write(tag, dataOutputStream);
        }
    }
    
    public static CompoundTag read(final Path path) throws IOException {
        if (!Files.exists(path, new LinkOption[0])) {
            return null;
        }
        CompoundTag var3;
        try (final InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);
             final DataInputStream dataInputStream = new DataInputStream(inputStream)) {
            var3 = read(dataInputStream, NbtAccounter.unlimitedHeap());
        }
        return var3;
    }
    
    public static CompoundTag read(final DataInput input) throws IOException {
        return read(input, NbtAccounter.unlimitedHeap());
    }
    
    public static CompoundTag read(DataInput input, final NbtAccounter accounter) throws IOException {
        if (input instanceof final ByteBufInputStream byteBufInputStream) {
            input = new DataInputStream(new LimitStream(byteBufInputStream, accounter));
        }
        final Tag unnamedTag = readUnnamedTag(input, accounter);
        if (unnamedTag instanceof final CompoundTag compoundTag) {
            return compoundTag;
        }
        throw new IOException("Root tag must be a named compound tag");
    }
    
    public static void write(final CompoundTag tag, final DataOutput output) throws IOException {
        writeUnnamedTagWithFallback(tag, output);
    }
    
    public static void parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
        final TagType<?> type = TagTypes.getType(input.readByte());
        if (type == EndTag.TYPE) {
            if (visitor.visitRootEntry(EndTag.TYPE) == StreamTagVisitor.ValueResult.CONTINUE) {
                visitor.visitEnd();
            }
        }
        else {
            switch (visitor.visitRootEntry(type)) {
                case BREAK: {
                    StringTag.skipString(input);
                    type.skip(input, accounter);
                    break;
                }
                case CONTINUE: {
                    StringTag.skipString(input);
                    type.parse(input, visitor, accounter);
                    break;
                }
            }
        }
    }
    
    public static Tag readAnyTag(final DataInput input, final NbtAccounter accounter) throws IOException {
        final byte _byte = input.readByte();
        return (_byte == 0) ? EndTag.INSTANCE : readTagSafe(input, accounter, _byte);
    }
    
    public static void writeAnyTag(final Tag tag, final DataOutput output) throws IOException {
        output.writeByte(tag.getId());
        if (tag.getId() != 0) {
            tag.write(output);
        }
    }
    
    public static void writeUnnamedTag(final Tag tag, final DataOutput output) throws IOException {
        output.writeByte(tag.getId());
        if (tag.getId() != 0) {
            output.writeUTF("");
            tag.write(output);
        }
    }
    
    public static void writeUnnamedTagWithFallback(final Tag tag, final DataOutput output) throws IOException {
        writeUnnamedTag(tag, new StringFallbackDataOutput(output));
    }
    
    @VisibleForTesting
    public static Tag readUnnamedTag(final DataInput input, final NbtAccounter accounter) throws IOException {
        final byte _byte = input.readByte();
        if (_byte == 0) {
            return EndTag.INSTANCE;
        }
        StringTag.skipString(input);
        return readTagSafe(input, accounter, _byte);
    }
    
    private static Tag readTagSafe(final DataInput input, final NbtAccounter accounter, final byte type) {
        try {
            return (Tag)TagTypes.getType(type).load(input, accounter);
        }
        catch (final IOException var6) {
            final CrashReport crashReport = CrashReport.forThrowable(var6, "Loading NBT data");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("NBT Tag");
            crashReportCategory.setDetail("Tag type", type);
            throw new ReportedNbtException(crashReport);
        }
    }
    
    static {
        SYNC_OUTPUT_OPTIONS = new OpenOption[] { StandardOpenOption.SYNC, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING };
    }
    
    public static class StringFallbackDataOutput extends DelegateDataOutput
    {
        public StringFallbackDataOutput(final DataOutput parent) {
            super(parent);
        }
        
        @Override
        public void writeUTF(final String value) throws IOException {
            try {
                super.writeUTF(value);
            }
            catch (final UTFDataFormatException var3) {
                Util.logAndPauseIfInIde("Failed to write NBT String", var3);
                super.writeUTF("");
            }
        }
    }
}
