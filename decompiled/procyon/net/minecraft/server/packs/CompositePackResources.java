// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import java.io.IOException;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.Objects;
import java.util.HashMap;
import java.util.Iterator;
import net.minecraft.resources.Identifier;
import java.io.InputStream;
import net.minecraft.server.packs.resources.IoSupplier;
import java.util.Collection;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;

public class CompositePackResources implements PackResources
{
    private final PackResources primaryPackResources;
    private final List<PackResources> packResourcesStack;
    
    public CompositePackResources(final PackResources primaryPackResources, final List<PackResources> packResourcesStack) {
        this.primaryPackResources = primaryPackResources;
        final List<PackResources> list = new ArrayList<PackResources>(packResourcesStack.size() + 1);
        list.addAll(Lists.reverse(packResourcesStack));
        list.add(primaryPackResources);
        this.packResourcesStack = List.copyOf((Collection<? extends PackResources>)list);
    }
    
    @Override
    public IoSupplier<InputStream> getRootResource(final String... elements) {
        return this.primaryPackResources.getRootResource(elements);
    }
    
    @Override
    public IoSupplier<InputStream> getResource(final PackType packType, final Identifier location) {
        for (final PackResources packResources : this.packResourcesStack) {
            final IoSupplier<InputStream> resource = packResources.getResource(packType, location);
            if (resource != null) {
                return resource;
            }
        }
        return null;
    }
    
    @Override
    public void listResources(final PackType packType, final String namespace, final String path, final ResourceOutput resourceOutput) {
        final Map<Identifier, IoSupplier<InputStream>> map = new HashMap<Identifier, IoSupplier<InputStream>>();
        for (final PackResources packResources2 : this.packResourcesStack) {
            final PackResources packResources = packResources2;
            final Map<Identifier, IoSupplier<InputStream>> obj = map;
            Objects.requireNonNull((HashMap)obj);
            packResources2.listResources(packType, namespace, path, obj::putIfAbsent);
        }
        map.forEach(resourceOutput);
    }
    
    @Override
    public Set<String> getNamespaces(final PackType type) {
        final Set<String> set = new HashSet<String>();
        for (final PackResources packResources : this.packResourcesStack) {
            set.addAll(packResources.getNamespaces(type));
        }
        return set;
    }
    
    @Override
    public <T> T getMetadataSection(final MetadataSectionType<T> type) throws IOException {
        return this.primaryPackResources.getMetadataSection(type);
    }
    
    @Override
    public PackLocationInfo location() {
        return this.primaryPackResources.location();
    }
    
    @Override
    public void close() {
        this.packResourcesStack.forEach(PackResources::close);
    }
}
