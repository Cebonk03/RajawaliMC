// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.map;

import java.util.concurrent.Executor;
import net.minecraft.util.Util;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.util.zip.DeflaterOutputStream;
import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.InflaterInputStream;
import java.io.FileInputStream;
import com.google.common.base.Preconditions;
import java.util.concurrent.CompletableFuture;
import java.security.NoSuchAlgorithmException;
import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import java.io.File;
import org.bukkit.map.MapPalette;

public class CraftMapColorCache implements MapPalette.MapColorCache
{
    private static final String MD5_CACHE_HASH = "E88EDD068D12D39934B40E8B6B124C83";
    private static final File CACHE_FILE;
    private byte[] cache;
    private final Logger logger;
    private boolean cached;
    private final AtomicBoolean running;
    
    public CraftMapColorCache(final Logger logger) {
        this.cached = false;
        this.running = new AtomicBoolean(false);
        this.logger = logger;
    }
    
    private static CraftMapColorCache dryRun() {
        final CraftMapColorCache mapColorCache = new CraftMapColorCache(Logger.getGlobal());
        mapColorCache.cache = new byte[16777216];
        mapColorCache.buildCache();
        return mapColorCache;
    }
    
    public static void main(final String[] args) {
        final CraftMapColorCache craftMapColorCache = dryRun();
        try {
            final byte[] hash = MessageDigest.getInstance("MD5").digest(craftMapColorCache.cache);
            System.out.println("MD5_CACHE_HASH: " + bytesToString(hash));
        }
        catch (final NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
    }
    
    public static String bytesToString(final byte[] bytes) {
        final char[] chars = "0123456789ABCDEF".toCharArray();
        final StringBuilder builder = new StringBuilder();
        for (final byte value : bytes) {
            final int first = (value & 0xF0) >> 4;
            final int second = value & 0xF;
            builder.append(chars[first]);
            builder.append(chars[second]);
        }
        return builder.toString();
    }
    
    public CompletableFuture<Void> initCache() {
        Preconditions.checkState(!this.cached && !this.running.getAndSet(true), (Object)"Cache is already build or is currently being build");
        this.cache = new byte[16777216];
        if (!CraftMapColorCache.CACHE_FILE.exists()) {
            this.logger.info("Map color cache not found, building it in the background");
            return this.buildAndSaveCache();
        }
        byte[] fileContent;
        try (final InputStream inputStream = new InflaterInputStream(new FileInputStream(CraftMapColorCache.CACHE_FILE))) {
            fileContent = inputStream.readAllBytes();
        }
        catch (final IOException e) {
            this.logger.warning("Error while reading map color cache");
            e.printStackTrace();
            return CompletableFuture.completedFuture((Void)null);
        }
        byte[] hash;
        try {
            hash = MessageDigest.getInstance("MD5").digest(fileContent);
        }
        catch (final NoSuchAlgorithmException e2) {
            this.logger.warning("Error while hashing map color cache");
            e2.printStackTrace();
            return CompletableFuture.completedFuture((Void)null);
        }
        if (!"E88EDD068D12D39934B40E8B6B124C83".equals(bytesToString(hash))) {
            this.logger.info("Map color cache hash invalid, rebuilding cache in the background");
            return this.buildAndSaveCache();
        }
        System.arraycopy(fileContent, 0, this.cache, 0, fileContent.length);
        this.cached = true;
        return CompletableFuture.completedFuture((Void)null);
    }
    
    private void buildCache() {
        for (int r = 0; r < 256; ++r) {
            for (int g = 0; g < 256; ++g) {
                for (int b = 0; b < 256; ++b) {
                    final Color color = new Color(r, g, b);
                    this.cache[this.toInt(color)] = MapPalette.matchColor(color);
                }
            }
        }
    }
    
    private CompletableFuture<Void> buildAndSaveCache() {
        return CompletableFuture.runAsync(() -> {
            this.buildCache();
            if (!CraftMapColorCache.CACHE_FILE.exists()) {
                try {
                    if (!CraftMapColorCache.CACHE_FILE.createNewFile()) {
                        this.cached = true;
                        return;
                    }
                }
                catch (final IOException e) {
                    this.logger.warning("Error while building map color cache");
                    e.printStackTrace();
                    this.cached = true;
                    return;
                }
            }
            try {
                new DeflaterOutputStream(new FileOutputStream(CraftMapColorCache.CACHE_FILE));
                final DeflaterOutputStream deflaterOutputStream;
                try (final OutputStream outputStream = deflaterOutputStream) {
                    outputStream.write(this.cache);
                }
            }
            catch (final IOException e2) {
                this.logger.warning("Error while building map color cache");
                e2.printStackTrace();
                this.cached = true;
                return;
            }
            this.cached = true;
            this.logger.info("Map color cache build successfully");
        }, Util.backgroundExecutor());
    }
    
    private int toInt(final Color color) {
        return color.getRGB() & 0xFFFFFF;
    }
    
    @Override
    public synchronized boolean isCached() {
        return this.cached || (!this.running.get() && this.initCache().isDone());
    }
    
    @Override
    public byte matchColor(final Color color) {
        Preconditions.checkState(this.isCached(), (Object)"Cache not build yet");
        return this.cache[this.toInt(color)];
    }
    
    static {
        CACHE_FILE = new File("map-color-cache.dat");
    }
}
