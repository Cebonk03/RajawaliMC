// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import java.util.Optional;
import net.minecraft.server.packs.PackResources;
import java.util.stream.Stream;
import java.util.Map;
import java.util.function.Predicate;
import java.util.List;
import net.minecraft.resources.Identifier;
import java.util.Set;

public interface ResourceManager extends ResourceProvider
{
    Set<String> getNamespaces();
    
    List<Resource> getResourceStack(final Identifier p0);
    
    Map<Identifier, Resource> listResources(final String p0, final Predicate<Identifier> p1);
    
    Map<Identifier, List<Resource>> listResourceStacks(final String p0, final Predicate<Identifier> p1);
    
    Stream<PackResources> listPacks();
    
    public enum Empty implements ResourceManager
    {
        INSTANCE;
        
        @Override
        public Set<String> getNamespaces() {
            return Set.of();
        }
        
        @Override
        public Optional<Resource> getResource(final Identifier location) {
            return Optional.empty();
        }
        
        @Override
        public List<Resource> getResourceStack(final Identifier location) {
            return List.of();
        }
        
        @Override
        public Map<Identifier, Resource> listResources(final String path, final Predicate<Identifier> filter) {
            return Map.of();
        }
        
        @Override
        public Map<Identifier, List<Resource>> listResourceStacks(final String path, final Predicate<Identifier> filter) {
            return Map.of();
        }
        
        @Override
        public Stream<PackResources> listPacks() {
            return Stream.of(new PackResources[0]);
        }
    }
}
