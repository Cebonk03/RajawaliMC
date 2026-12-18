// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data;

import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.nio.file.Path;

public class PackOutput
{
    private final Path outputFolder;
    
    public PackOutput(final Path outputFolder) {
        this.outputFolder = outputFolder;
    }
    
    public Path getOutputFolder() {
        return this.outputFolder;
    }
    
    public Path getOutputFolder(final Target target) {
        return this.getOutputFolder().resolve(target.directory);
    }
    
    public PathProvider createPathProvider(final Target target, final String kind) {
        return new PathProvider(this, target, kind);
    }
    
    public PathProvider createRegistryElementsPathProvider(final ResourceKey<? extends Registry<?>> registryKey) {
        return this.createPathProvider(Target.DATA_PACK, Registries.elementsDirPath(registryKey));
    }
    
    public PathProvider createRegistryTagsPathProvider(final ResourceKey<? extends Registry<?>> registryKey) {
        return this.createPathProvider(Target.DATA_PACK, Registries.tagsDirPath(registryKey));
    }
    
    public static class PathProvider
    {
        private final Path root;
        private final String kind;
        
        PathProvider(final PackOutput output, final Target target, final String kind) {
            this.root = output.getOutputFolder(target);
            this.kind = kind;
        }
        
        public Path file(final Identifier location, final String extension) {
            return this.root.resolve(location.getNamespace()).resolve(this.kind).resolve(location.getPath() + "." + extension);
        }
        
        public Path json(final Identifier location) {
            return this.root.resolve(location.getNamespace()).resolve(this.kind).resolve(location.getPath() + ".json");
        }
        
        public Path json(final ResourceKey<?> key) {
            return this.root.resolve(key.identifier().getNamespace()).resolve(this.kind).resolve(key.identifier().getPath() + ".json");
        }
    }
    
    public enum Target
    {
        DATA_PACK("data"), 
        RESOURCE_PACK("assets"), 
        REPORTS("reports");
        
        final String directory;
        
        private Target(final String directory) {
            this.directory = directory;
        }
    }
}
