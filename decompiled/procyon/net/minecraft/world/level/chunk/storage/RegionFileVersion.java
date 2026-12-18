// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import com.mojang.logging.LogUtils;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.InflaterInputStream;
import java.util.zip.DeflaterOutputStream;
import net.minecraft.util.FastBufferedInputStream;
import net.jpountz.lz4.LZ4BlockInputStream;
import java.io.BufferedOutputStream;
import net.jpountz.lz4.LZ4BlockOutputStream;
import java.io.IOException;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.io.OutputStream;
import java.io.InputStream;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.slf4j.Logger;

public class RegionFileVersion
{
    private static final Logger LOGGER;
    public static final Int2ObjectMap<RegionFileVersion> VERSIONS;
    private static final Object2ObjectMap<String, RegionFileVersion> VERSIONS_BY_NAME;
    public static final RegionFileVersion VERSION_GZIP;
    public static final RegionFileVersion VERSION_DEFLATE;
    public static final RegionFileVersion VERSION_NONE;
    public static final RegionFileVersion VERSION_LZ4;
    public static final RegionFileVersion VERSION_CUSTOM;
    public static final RegionFileVersion DEFAULT;
    private static volatile RegionFileVersion selected;
    private final int id;
    private final String optionName;
    private final StreamWrapper<InputStream> inputWrapper;
    private final StreamWrapper<OutputStream> outputWrapper;
    
    public static RegionFileVersion getCompressionFormat() {
        return switch (GlobalConfiguration.get().unsupportedSettings.compressionFormat) {
            default -> throw new MatchException(null, null);
            case GZIP -> RegionFileVersion.VERSION_GZIP;
            case ZLIB -> RegionFileVersion.VERSION_DEFLATE;
            case LZ4 -> RegionFileVersion.VERSION_LZ4;
            case NONE -> RegionFileVersion.VERSION_NONE;
        };
    }
    
    private RegionFileVersion(final int id, final String optionName, final StreamWrapper<InputStream> inputWrapper, final StreamWrapper<OutputStream> outputWrapper) {
        this.id = id;
        this.optionName = optionName;
        this.inputWrapper = inputWrapper;
        this.outputWrapper = outputWrapper;
    }
    
    private static RegionFileVersion register(final RegionFileVersion fileVersion) {
        RegionFileVersion.VERSIONS.put(fileVersion.id, fileVersion);
        if (fileVersion.optionName != null) {
            RegionFileVersion.VERSIONS_BY_NAME.put(fileVersion.optionName, fileVersion);
        }
        return fileVersion;
    }
    
    public static RegionFileVersion fromId(final int id) {
        return RegionFileVersion.VERSIONS.get(id);
    }
    
    public static void configure(final String optionValue) {
        final RegionFileVersion regionFileVersion = RegionFileVersion.VERSIONS_BY_NAME.get(optionValue);
        if (regionFileVersion != null) {
            RegionFileVersion.selected = regionFileVersion;
        }
        else {
            RegionFileVersion.LOGGER.error("Invalid `region-file-compression` value `{}` in server.properties. Please use one of: {}", optionValue, String.join(", ", RegionFileVersion.VERSIONS_BY_NAME.keySet()));
        }
    }
    
    public static RegionFileVersion getSelected() {
        return RegionFileVersion.selected;
    }
    
    public static boolean isValidVersion(final int id) {
        return RegionFileVersion.VERSIONS.containsKey(id);
    }
    
    public int getId() {
        return this.id;
    }
    
    public OutputStream wrap(final OutputStream outputStream) throws IOException {
        return this.outputWrapper.wrap(outputStream);
    }
    
    public InputStream wrap(final InputStream inputStream) throws IOException {
        return this.inputWrapper.wrap(inputStream);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        VERSIONS = new Int2ObjectOpenHashMap<RegionFileVersion>();
        VERSIONS_BY_NAME = new Object2ObjectOpenHashMap<String, RegionFileVersion>();
        VERSION_GZIP = register(new RegionFileVersion(1, (String)null, inputWrapper -> {
            new FastBufferedInputStream(new GZIPInputStream(inputWrapper));
            return;
        }, outputWrapper -> {
            new BufferedOutputStream(new GZIPOutputStream(outputWrapper));
            return;
        }));
        VERSION_DEFLATE = register(new RegionFileVersion(2, "deflate", inputWrapper -> {
            new FastBufferedInputStream(new InflaterInputStream(inputWrapper));
            return;
        }, outputWrapper -> {
            new BufferedOutputStream(new DeflaterOutputStream(outputWrapper));
            return;
        }));
        VERSION_NONE = register(new RegionFileVersion(3, "none", FastBufferedInputStream::new, BufferedOutputStream::new));
        VERSION_LZ4 = register(new RegionFileVersion(4, "lz4", stream -> {
            new FastBufferedInputStream(new LZ4BlockInputStream(stream));
            return;
        }, stream -> {
            new BufferedOutputStream(new LZ4BlockOutputStream(stream));
            return;
        }));
        VERSION_CUSTOM = register(new RegionFileVersion(127, null, inputWrapper -> {
            throw new UnsupportedOperationException();
        }, outputWrapper -> {
            throw new UnsupportedOperationException();
        }));
        DEFAULT = RegionFileVersion.VERSION_DEFLATE;
        RegionFileVersion.selected = RegionFileVersion.DEFAULT;
    }
    
    @FunctionalInterface
    interface StreamWrapper<O>
    {
        O wrap(final O p0) throws IOException;
    }
}
