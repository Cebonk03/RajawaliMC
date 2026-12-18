// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.resources;

import java.util.List;
import net.minecraft.server.packs.resources.Resource;
import java.util.Map;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;

public class FileToIdConverter
{
    private final String prefix;
    private final String extension;
    
    public FileToIdConverter(final String prefix, final String extension) {
        this.prefix = prefix;
        this.extension = extension;
    }
    
    public static FileToIdConverter json(final String name) {
        return new FileToIdConverter(name, ".json");
    }
    
    public static FileToIdConverter registry(final ResourceKey<? extends Registry<?>> registryKey) {
        return json(Registries.elementsDirPath(registryKey));
    }
    
    public Identifier idToFile(final Identifier id) {
        return id.withPath(this.prefix + "/" + id.getPath() + this.extension);
    }
    
    public Identifier fileToId(final Identifier file) {
        final String path = file.getPath();
        return file.withPath(path.substring(this.prefix.length() + 1, path.length() - this.extension.length()));
    }
    
    public Map<Identifier, Resource> listMatchingResources(final ResourceManager resourceManager) {
        return resourceManager.listResources(this.prefix, location -> location.getPath().endsWith(this.extension));
    }
    
    public Map<Identifier, List<Resource>> listMatchingResourceStacks(final ResourceManager resourceManager) {
        return resourceManager.listResourceStacks(this.prefix, location -> location.getPath().endsWith(this.extension));
    }
}
