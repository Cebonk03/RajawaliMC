// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import java.io.Writer;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.function.Supplier;
import java.io.FilterInputStream;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import com.mojang.logging.LogUtils;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.Iterator;
import java.io.IOException;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.io.InputStream;
import java.util.Optional;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.resources.Identifier;
import java.util.function.Predicate;
import net.minecraft.server.packs.PackResources;
import com.google.common.collect.Lists;
import net.minecraft.server.packs.PackType;
import java.util.List;
import org.slf4j.Logger;

public class FallbackResourceManager implements ResourceManager
{
    static final Logger LOGGER;
    protected final List<PackEntry> fallbacks;
    private final PackType type;
    private final String namespace;
    
    public FallbackResourceManager(final PackType type, final String namespace) {
        this.fallbacks = (List<PackEntry>)Lists.newArrayList();
        this.type = type;
        this.namespace = namespace;
    }
    
    public void push(final PackResources resources) {
        this.pushInternal(resources.packId(), resources, null);
    }
    
    public void push(final PackResources resources, final Predicate<Identifier> filter) {
        this.pushInternal(resources.packId(), resources, filter);
    }
    
    public void pushFilterOnly(final String name, final Predicate<Identifier> filter) {
        this.pushInternal(name, null, filter);
    }
    
    private void pushInternal(final String name, final PackResources resources, final Predicate<Identifier> filter) {
        this.fallbacks.add(new PackEntry(name, resources, filter));
    }
    
    @Override
    public Set<String> getNamespaces() {
        return ImmutableSet.of(this.namespace);
    }
    
    @Override
    public Optional<Resource> getResource(final Identifier location) {
        for (int i = this.fallbacks.size() - 1; i >= 0; --i) {
            final PackEntry packEntry = this.fallbacks.get(i);
            final PackResources packResources = packEntry.resources;
            if (packResources != null) {
                final IoSupplier<InputStream> resource = packResources.getResource(this.type, location);
                if (resource != null) {
                    final IoSupplier<ResourceMetadata> ioSupplier = this.createStackMetadataFinder(location, i);
                    return Optional.of(createResource(packResources, location, resource, ioSupplier));
                }
            }
            if (packEntry.isFiltered(location)) {
                FallbackResourceManager.LOGGER.warn("Resource {} not found, but was filtered by pack {}", location, packEntry.name);
                return Optional.empty();
            }
        }
        return Optional.empty();
    }
    
    private static Resource createResource(final PackResources source, final Identifier location, final IoSupplier<InputStream> streamSupplier, final IoSupplier<ResourceMetadata> metadataSupplier) {
        return new Resource(source, wrapForDebug(location, source, streamSupplier), metadataSupplier);
    }
    
    private static IoSupplier<InputStream> wrapForDebug(final Identifier location, final PackResources packResources, final IoSupplier<InputStream> stream) {
        return (IoSupplier<InputStream>)(FallbackResourceManager.LOGGER.isDebugEnabled() ? (() -> new LeakedResourceWarningInputStream(stream.get(), location, packResources.packId())) : stream);
    }
    
    @Override
    public List<Resource> getResourceStack(final Identifier location) {
        final Identifier metadataLocation = getMetadataLocation(location);
        final List<Resource> list = new ArrayList<Resource>();
        boolean flag = false;
        String string = null;
        for (int i = this.fallbacks.size() - 1; i >= 0; --i) {
            final PackEntry packEntry = this.fallbacks.get(i);
            final PackResources packResources = packEntry.resources;
            if (packResources != null) {
                final IoSupplier<InputStream> resource = packResources.getResource(this.type, location);
                if (resource != null) {
                    IoSupplier<ResourceMetadata> ioSupplier;
                    if (flag) {
                        ioSupplier = ResourceMetadata.EMPTY_SUPPLIER;
                    }
                    else {
                        ioSupplier = (() -> {
                            final IoSupplier<InputStream> resource2 = packResources.getResource(this.type, metadataLocation);
                            return (resource2 != null) ? parseMetadata(resource2) : ResourceMetadata.EMPTY;
                        });
                    }
                    list.add(new Resource(packResources, resource, ioSupplier));
                }
            }
            if (packEntry.isFiltered(location)) {
                string = packEntry.name;
                break;
            }
            if (packEntry.isFiltered(metadataLocation)) {
                flag = true;
            }
        }
        if (list.isEmpty() && string != null) {
            FallbackResourceManager.LOGGER.warn("Resource {} not found, but was filtered by pack {}", location, string);
        }
        return Lists.reverse(list);
    }
    
    private static boolean isMetadata(final Identifier location) {
        return location.getPath().endsWith(".mcmeta");
    }
    
    private static Identifier getIdentifierFromMetadata(final Identifier metadataIdentifier) {
        final String sub = metadataIdentifier.getPath().substring(0, metadataIdentifier.getPath().length() - ".mcmeta".length());
        return metadataIdentifier.withPath(sub);
    }
    
    static Identifier getMetadataLocation(final Identifier location) {
        return location.withPath(location.getPath() + ".mcmeta");
    }
    
    @Override
    public Map<Identifier, Resource> listResources(final String path, final Predicate<Identifier> filter) {
        record ResourceWithSourceAndIndex(PackResources packResources, IoSupplier<InputStream> resource, int packIndex) {}
        final Map<Identifier, ResourceWithSourceAndIndex> map = new HashMap<Identifier, ResourceWithSourceAndIndex>();
        final Map<Identifier, ResourceWithSourceAndIndex> map2 = new HashMap<Identifier, ResourceWithSourceAndIndex>();
        for (int size = this.fallbacks.size(), i = 0; i < size; ++i) {
            final PackEntry packEntry = this.fallbacks.get(i);
            packEntry.filterAll(map.keySet());
            packEntry.filterAll(map2.keySet());
            final PackResources packResources = packEntry.resources;
            if (packResources != null) {
                final int i2 = i;
                packResources.listResources(this.type, this.namespace, path, (location, inputStream) -> {
                    if (isMetadata(location)) {
                        if (filter.test(getIdentifierFromMetadata(location))) {
                            map1.put(location, new ResourceWithSourceAndIndex(packResources, inputStream, i1));
                        }
                    }
                    else if (filter.test(location)) {
                        map.put(location, new ResourceWithSourceAndIndex(packResources, inputStream, i1));
                    }
                    return;
                });
            }
        }
        final Map<Identifier, Resource> map3 = (Map<Identifier, Resource>)Maps.newTreeMap();
        map.forEach((location, resource) -> {
            final Identifier metadataLocation = getMetadataLocation(location);
            final ResourceWithSourceAndIndex resourceWithSourceAndIndex = map1.get(metadataLocation);
            IoSupplier<ResourceMetadata> ioSupplier;
            if (resourceWithSourceAndIndex != null && resourceWithSourceAndIndex.packIndex >= resource.packIndex) {
                ioSupplier = convertToMetadata(resourceWithSourceAndIndex.resource);
            }
            else {
                ioSupplier = ResourceMetadata.EMPTY_SUPPLIER;
            }
            map2.put(location, createResource(resource.packResources, location, resource.resource, ioSupplier));
            return;
        });
        return map3;
    }
    
    private IoSupplier<ResourceMetadata> createStackMetadataFinder(final Identifier location, final int fallbackIndex) {
        return () -> {
            final Identifier metadataLocation = getMetadataLocation(location);
            int i = this.fallbacks.size() - 1;
            while (i >= fallbackIndex) {
                final PackEntry packEntry = this.fallbacks.get(i);
                final PackResources packResources = packEntry.resources;
                if (packResources != null) {
                    final IoSupplier<InputStream> resource = packResources.getResource(this.type, metadataLocation);
                    if (resource != null) {
                        return parseMetadata(resource);
                    }
                }
                if (packEntry.isFiltered(metadataLocation)) {
                    break;
                }
                else {
                    --i;
                }
            }
            return ResourceMetadata.EMPTY;
        };
    }
    
    private static IoSupplier<ResourceMetadata> convertToMetadata(final IoSupplier<InputStream> streamSupplier) {
        return () -> parseMetadata(streamSupplier);
    }
    
    private static ResourceMetadata parseMetadata(final IoSupplier<InputStream> streamSupplier) throws IOException {
        ResourceMetadata var2;
        try (final InputStream inputStream = streamSupplier.get()) {
            var2 = ResourceMetadata.fromJsonStream(inputStream);
        }
        return var2;
    }
    
    private static void applyPackFiltersToExistingResources(final PackEntry packEntry, final Map<Identifier, EntryStack> resources) {
        for (final EntryStack entryStack : resources.values()) {
            if (packEntry.isFiltered(entryStack.fileLocation)) {
                entryStack.fileSources.clear();
            }
            else {
                if (!packEntry.isFiltered(entryStack.metadataLocation())) {
                    continue;
                }
                entryStack.metaSources.clear();
            }
        }
    }
    
    private void listPackResources(final PackEntry entry, final String path, final Predicate<Identifier> filter, final Map<Identifier, EntryStack> output) {
        final PackResources packResources = entry.resources;
        if (packResources != null) {
            packResources.listResources(this.type, this.namespace, path, (id, inputStream) -> {
                if (isMetadata(id)) {
                    final Identifier identifierFromMetadata = getIdentifierFromMetadata(id);
                    if (!(!filter.test(identifierFromMetadata))) {
                        output.computeIfAbsent(identifierFromMetadata, EntryStack::new).metaSources.put(packResources, inputStream);
                    }
                }
                else if (!(!filter.test(id))) {
                    output.computeIfAbsent(id, EntryStack::new).fileSources.add(new ResourceWithSource(packResources, inputStream));
                }
            });
        }
    }
    
    @Override
    public Map<Identifier, List<Resource>> listResourceStacks(final String path, final Predicate<Identifier> filter) {
        final Map<Identifier, EntryStack> map = (Map<Identifier, EntryStack>)Maps.newHashMap();
        for (final PackEntry packEntry : this.fallbacks) {
            applyPackFiltersToExistingResources(packEntry, map);
            this.listPackResources(packEntry, path, filter, map);
        }
        final TreeMap<Identifier, List<Resource>> map2 = Maps.newTreeMap();
        for (final EntryStack entryStack : map.values()) {
            if (!entryStack.fileSources.isEmpty()) {
                final List<Resource> list = new ArrayList<Resource>();
                for (final ResourceWithSource resourceWithSource : entryStack.fileSources) {
                    final PackResources packResources = resourceWithSource.source;
                    final IoSupplier<InputStream> ioSupplier = entryStack.metaSources.get(packResources);
                    final IoSupplier<ResourceMetadata> ioSupplier2 = (ioSupplier != null) ? convertToMetadata(ioSupplier) : ResourceMetadata.EMPTY_SUPPLIER;
                    list.add(createResource(packResources, entryStack.fileLocation, resourceWithSource.resource, ioSupplier2));
                }
                map2.put(entryStack.fileLocation, list);
            }
        }
        return map2;
    }
    
    @Override
    public Stream<PackResources> listPacks() {
        return this.fallbacks.stream().map(fallback -> fallback.resources).filter(Objects::nonNull);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record EntryStack(Identifier fileLocation, Identifier metadataLocation, List<ResourceWithSource> fileSources, Map<PackResources, IoSupplier<InputStream>> metaSources) {
        EntryStack(final Identifier fileLocation) {
            this(fileLocation, FallbackResourceManager.getMetadataLocation(fileLocation), new ArrayList<ResourceWithSource>(), new Object2ObjectArrayMap<PackResources, IoSupplier<InputStream>>());
        }
    }
    
    static class LeakedResourceWarningInputStream extends FilterInputStream
    {
        private final Supplier<String> message;
        private boolean closed;
        
        public LeakedResourceWarningInputStream(final InputStream inputStream, final Identifier resourceLocation, final String packName) {
            super(inputStream);
            final Exception exception = new Exception("Stacktrace");
            this.message = (() -> {
                final StringWriter stringWriter = new StringWriter();
                exception.printStackTrace(new PrintWriter(stringWriter));
                return "Leaked resource: '" + String.valueOf(resourceLocation) + "' loaded from pack: '" + packName + "'\n" + String.valueOf(stringWriter);
            });
        }
        
        @Override
        public void close() throws IOException {
            super.close();
            this.closed = true;
        }
        
        @Override
        protected void finalize() throws Throwable {
            if (!this.closed) {
                FallbackResourceManager.LOGGER.warn("{}", this.message.get());
            }
            super.finalize();
        }
    }
    
    record PackEntry(String name, PackResources resources, Predicate<Identifier> filter) {
        public void filterAll(final Collection<Identifier> locations) {
            if (this.filter != null) {
                locations.removeIf(this.filter);
            }
        }
        
        public boolean isFiltered(final Identifier location) {
            return this.filter != null && this.filter.test(location);
        }
    }
    
    record ResourceWithSource(PackResources source, IoSupplier<InputStream> resource) {}
}
