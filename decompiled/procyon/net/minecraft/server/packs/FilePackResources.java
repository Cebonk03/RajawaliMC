// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import java.io.Closeable;
import org.apache.commons.io.IOUtils;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.nio.file.Path;
import java.io.File;
import net.minecraft.server.packs.repository.Pack;
import com.mojang.logging.LogUtils;
import com.google.common.annotations.VisibleForTesting;
import java.util.Enumeration;
import com.google.common.collect.Sets;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.io.InputStream;
import net.minecraft.server.packs.resources.IoSupplier;
import java.util.Locale;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public class FilePackResources extends AbstractPackResources
{
    static final Logger LOGGER;
    private final SharedZipFileAccess zipFileAccess;
    private final String prefix;
    
    FilePackResources(final PackLocationInfo location, final SharedZipFileAccess zipFileAccess, final String prefix) {
        super(location);
        this.zipFileAccess = zipFileAccess;
        this.prefix = prefix;
    }
    
    private static String getPathFromLocation(final PackType packType, final Identifier location) {
        return String.format(Locale.ROOT, "%s/%s/%s", packType.getDirectory(), location.getNamespace(), location.getPath());
    }
    
    @Override
    public IoSupplier<InputStream> getRootResource(final String... elements) {
        return this.getResource(String.join("/", (CharSequence[])elements));
    }
    
    @Override
    public IoSupplier<InputStream> getResource(final PackType packType, final Identifier location) {
        return this.getResource(getPathFromLocation(packType, location));
    }
    
    private String addPrefix(final String resourcePath) {
        return this.prefix.isEmpty() ? resourcePath : (this.prefix + "/" + resourcePath);
    }
    
    private IoSupplier<InputStream> getResource(final String resourcePath) {
        final ZipFile zipFile = this.zipFileAccess.getOrCreateZipFile();
        if (zipFile == null) {
            return null;
        }
        final ZipEntry entry = zipFile.getEntry(this.addPrefix(resourcePath));
        return (entry == null) ? null : IoSupplier.create(zipFile, entry);
    }
    
    @Override
    public Set<String> getNamespaces(final PackType type) {
        final ZipFile zipFile = this.zipFileAccess.getOrCreateZipFile();
        if (zipFile == null) {
            return Set.of();
        }
        final Enumeration<? extends ZipEntry> enumeration = zipFile.entries();
        final Set<String> set = (Set<String>)Sets.newHashSet();
        final String string = this.addPrefix(type.getDirectory());
        while (enumeration.hasMoreElements()) {
            final ZipEntry zipEntry = (ZipEntry)enumeration.nextElement();
            final String name = zipEntry.getName();
            final String string2 = extractNamespace(string, name);
            if (!string2.isEmpty()) {
                if (Identifier.isValidNamespace(string2)) {
                    set.add(string2);
                }
                else {
                    FilePackResources.LOGGER.warn("Non [a-z0-9_.-] character in namespace {} in pack {}, ignoring", string2, this.zipFileAccess.file);
                }
            }
        }
        return set;
    }
    
    @VisibleForTesting
    public static String extractNamespace(final String directory, final String name) {
        if (!name.startsWith(directory)) {
            return "";
        }
        final int len = directory.length();
        final int index = name.indexOf(47, len);
        return (index == -1) ? name.substring(len) : name.substring(len, index);
    }
    
    @Override
    public void close() {
        this.zipFileAccess.close();
    }
    
    @Override
    public void listResources(final PackType packType, final String namespace, final String path, final PackResources.ResourceOutput resourceOutput) {
        final ZipFile zipFile = this.zipFileAccess.getOrCreateZipFile();
        if (zipFile != null) {
            final Enumeration<? extends ZipEntry> enumeration = zipFile.entries();
            final String string = this.addPrefix(packType.getDirectory() + "/" + namespace);
            final String string2 = string + path;
            while (enumeration.hasMoreElements()) {
                final ZipEntry zipEntry = (ZipEntry)enumeration.nextElement();
                if (!zipEntry.isDirectory()) {
                    final String name = zipEntry.getName();
                    if (!name.startsWith(string2)) {
                        continue;
                    }
                    final String sub = name.substring(string.length());
                    final Identifier identifier = Identifier.tryBuild(namespace, sub);
                    if (identifier != null) {
                        resourceOutput.accept(identifier, IoSupplier.create(zipFile, zipEntry));
                    }
                    else {
                        FilePackResources.LOGGER.warn("Invalid path in datapack: {}:{}, ignoring", namespace, sub);
                    }
                }
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public static class FileResourcesSupplier implements Pack.ResourcesSupplier
    {
        private final File content;
        
        public FileResourcesSupplier(final Path content) {
            this(content.toFile());
        }
        
        public FileResourcesSupplier(final File content) {
            this.content = content;
        }
        
        @Override
        public PackResources openPrimary(final PackLocationInfo location) {
            final SharedZipFileAccess sharedZipFileAccess = new SharedZipFileAccess(this.content);
            return new FilePackResources(location, sharedZipFileAccess, "");
        }
        
        @Override
        public PackResources openFull(final PackLocationInfo location, final Pack.Metadata metadata) {
            final SharedZipFileAccess sharedZipFileAccess = new SharedZipFileAccess(this.content);
            final PackResources packResources = new FilePackResources(location, sharedZipFileAccess, "");
            final List<String> list = metadata.overlays();
            if (list.isEmpty()) {
                return packResources;
            }
            final List<PackResources> list2 = new ArrayList<PackResources>(list.size());
            for (final String string : list) {
                list2.add(new FilePackResources(location, sharedZipFileAccess, string));
            }
            return new CompositePackResources(packResources, list2);
        }
    }
    
    static class SharedZipFileAccess implements AutoCloseable
    {
        final File file;
        private ZipFile zipFile;
        private boolean failedToLoad;
        
        SharedZipFileAccess(final File file) {
            this.file = file;
        }
        
        ZipFile getOrCreateZipFile() {
            if (this.failedToLoad) {
                return null;
            }
            if (this.zipFile == null) {
                try {
                    this.zipFile = new ZipFile(this.file);
                }
                catch (final IOException var2) {
                    FilePackResources.LOGGER.error("Failed to open pack {}", this.file, var2);
                    this.failedToLoad = true;
                    return null;
                }
            }
            return this.zipFile;
        }
        
        @Override
        public void close() {
            if (this.zipFile != null) {
                IOUtils.closeQuietly(this.zipFile);
                this.zipFile = null;
            }
        }
        
        @Override
        protected void finalize() throws Throwable {
            this.close();
            super.finalize();
        }
    }
}
