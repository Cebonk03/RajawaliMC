// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import java.util.Map;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.FileNotFoundException;
import java.util.Optional;
import net.minecraft.resources.Identifier;

@FunctionalInterface
public interface ResourceProvider
{
    public static final ResourceProvider EMPTY = location -> Optional.empty();
    
    Optional<Resource> getResource(final Identifier p0);
    
    default Resource getResourceOrThrow(final Identifier location) throws FileNotFoundException {
        return this.getResource(location).orElseThrow(() -> new FileNotFoundException(location.toString()));
    }
    
    default InputStream open(final Identifier location) throws IOException {
        return this.getResourceOrThrow(location).open();
    }
    
    default BufferedReader openAsReader(final Identifier location) throws IOException {
        return this.getResourceOrThrow(location).openAsReader();
    }
    
    default ResourceProvider fromMap(final Map<Identifier, Resource> resources) {
        return location -> Optional.ofNullable((Resource)resources.get(location));
    }
}
