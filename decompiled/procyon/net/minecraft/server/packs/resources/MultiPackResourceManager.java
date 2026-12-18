// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import com.mojang.logging.LogUtils;
import java.util.stream.Stream;
import java.util.TreeMap;
import java.util.Optional;
import java.io.IOException;
import net.minecraft.resources.Identifier;
import java.util.function.Predicate;
import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;
import java.util.Collection;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;

public class MultiPackResourceManager implements CloseableResourceManager
{
    private static final Logger LOGGER;
    private final Map<String, FallbackResourceManager> namespacedManagers;
    private final List<PackResources> packs;
    
    public MultiPackResourceManager(final PackType type, final List<PackResources> packs) {
        this.packs = List.copyOf((Collection<? extends PackResources>)packs);
        final Map<String, FallbackResourceManager> map = new HashMap<String, FallbackResourceManager>();
        final List<String> list = packs.stream().flatMap(resources -> resources.getNamespaces(type).stream()).distinct().toList();
        for (final PackResources packResources : packs) {
            final ResourceFilterSection packFilterSection = this.getPackFilterSection(packResources);
            final Set<String> namespaces = packResources.getNamespaces(type);
            final Predicate<Identifier> predicate = (packFilterSection != null) ? (location -> packFilterSection.isPathFiltered(location.getPath())) : null;
            for (final String string : list) {
                final boolean flag = namespaces.contains(string);
                final boolean flag2 = packFilterSection != null && packFilterSection.isNamespaceFiltered(string);
                if (flag || flag2) {
                    FallbackResourceManager fallbackResourceManager = map.get(string);
                    if (fallbackResourceManager == null) {
                        fallbackResourceManager = new FallbackResourceManager(type, string);
                        map.put(string, fallbackResourceManager);
                    }
                    if (flag && flag2) {
                        fallbackResourceManager.push(packResources, predicate);
                    }
                    else if (flag) {
                        fallbackResourceManager.push(packResources);
                    }
                    else {
                        fallbackResourceManager.pushFilterOnly(packResources.packId(), predicate);
                    }
                }
            }
        }
        this.namespacedManagers = map;
    }
    
    private ResourceFilterSection getPackFilterSection(final PackResources packResources) {
        try {
            return packResources.getMetadataSection(ResourceFilterSection.TYPE);
        }
        catch (final IOException var3) {
            MultiPackResourceManager.LOGGER.error("Failed to get filter section from pack {}", packResources.packId());
            return null;
        }
    }
    
    @Override
    public Set<String> getNamespaces() {
        return this.namespacedManagers.keySet();
    }
    
    @Override
    public Optional<Resource> getResource(final Identifier location) {
        final ResourceManager resourceManager = this.namespacedManagers.get(location.getNamespace());
        return (resourceManager != null) ? resourceManager.getResource(location) : Optional.empty();
    }
    
    @Override
    public List<Resource> getResourceStack(final Identifier location) {
        final ResourceManager resourceManager = this.namespacedManagers.get(location.getNamespace());
        return (resourceManager != null) ? resourceManager.getResourceStack(location) : List.of();
    }
    
    @Override
    public Map<Identifier, Resource> listResources(final String path, final Predicate<Identifier> filter) {
        checkTrailingDirectoryPath(path);
        final Map<Identifier, Resource> map = new TreeMap<Identifier, Resource>();
        for (final FallbackResourceManager fallbackResourceManager : this.namespacedManagers.values()) {
            map.putAll(fallbackResourceManager.listResources(path, filter));
        }
        return map;
    }
    
    @Override
    public Map<Identifier, List<Resource>> listResourceStacks(final String path, final Predicate<Identifier> filter) {
        checkTrailingDirectoryPath(path);
        final Map<Identifier, List<Resource>> map = new TreeMap<Identifier, List<Resource>>();
        for (final FallbackResourceManager fallbackResourceManager : this.namespacedManagers.values()) {
            map.putAll(fallbackResourceManager.listResourceStacks(path, filter));
        }
        return map;
    }
    
    private static void checkTrailingDirectoryPath(final String path) {
        if (path.endsWith("/")) {
            throw new IllegalArgumentException("Trailing slash in path " + path);
        }
    }
    
    @Override
    public Stream<PackResources> listPacks() {
        return this.packs.stream();
    }
    
    @Override
    public void close() {
        this.packs.forEach(PackResources::close);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
