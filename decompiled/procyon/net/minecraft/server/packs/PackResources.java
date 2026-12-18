// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import java.util.function.BiConsumer;
import net.minecraft.server.packs.repository.KnownPack;
import java.util.Optional;
import java.io.IOException;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import java.util.Set;
import net.minecraft.resources.Identifier;
import java.io.InputStream;
import net.minecraft.server.packs.resources.IoSupplier;

public interface PackResources extends AutoCloseable
{
    public static final String METADATA_EXTENSION = ".mcmeta";
    public static final String PACK_META = "pack.mcmeta";
    
    IoSupplier<InputStream> getRootResource(final String... p0);
    
    IoSupplier<InputStream> getResource(final PackType p0, final Identifier p1);
    
    void listResources(final PackType p0, final String p1, final String p2, final ResourceOutput p3);
    
    Set<String> getNamespaces(final PackType p0);
    
     <T> T getMetadataSection(final MetadataSectionType<T> p0) throws IOException;
    
    PackLocationInfo location();
    
    default String packId() {
        return this.location().id();
    }
    
    default Optional<KnownPack> knownPackInfo() {
        return this.location().knownPackInfo();
    }
    
    void close();
    
    @FunctionalInterface
    public interface ResourceOutput extends BiConsumer<Identifier, IoSupplier<InputStream>>
    {
    }
}
