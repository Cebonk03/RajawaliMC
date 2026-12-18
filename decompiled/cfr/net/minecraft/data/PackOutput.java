/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.data;

import java.nio.file.Path;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class PackOutput {
    private final Path outputFolder;
    private static transient /* synthetic */ String eAuUAoqkJy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PackOutput(Path outputFolder) {
        this.outputFolder = outputFolder;
    }

    public Path getOutputFolder() {
        return this.outputFolder;
    }

    public Path getOutputFolder(Target target) {
        return this.getOutputFolder().resolve(target.directory);
    }

    public PathProvider createPathProvider(Target target, String kind) {
        return new PathProvider(this, target, kind);
    }

    public PathProvider createRegistryElementsPathProvider(ResourceKey<? extends Registry<?>> registryKey) {
        return this.createPathProvider(Target.DATA_PACK, Registries.elementsDirPath(registryKey));
    }

    public PathProvider createRegistryTagsPathProvider(ResourceKey<? extends Registry<?>> registryKey) {
        return this.createPathProvider(Target.DATA_PACK, Registries.tagsDirPath(registryKey));
    }

    public static enum Target {
        DATA_PACK("data"),
        RESOURCE_PACK("assets"),
        REPORTS("reports");

        final String directory;

        private Target(String directory) {
            this.directory = directory;
        }
    }

    public static class PathProvider {
        private final Path root;
        private final String kind;
        private static transient /* synthetic */ String egahxXcbMa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        PathProvider(PackOutput output, Target target, String kind) {
            this.root = output.getOutputFolder(target);
            this.kind = kind;
        }

        public Path file(Identifier location, String extension) {
            return this.root.resolve(location.getNamespace()).resolve(this.kind).resolve(location.getPath() + "." + extension);
        }

        public Path json(Identifier location) {
            return this.root.resolve(location.getNamespace()).resolve(this.kind).resolve(location.getPath() + ".json");
        }

        public Path json(ResourceKey<?> key) {
            return this.root.resolve(key.identifier().getNamespace()).resolve(this.kind).resolve(key.identifier().getPath() + ".json");
        }
    }
}

