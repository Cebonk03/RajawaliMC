// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.repository;

import net.minecraft.server.packs.PathPackResources;
import java.nio.file.FileSystem;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.linkfs.LinkFileSystem;
import java.nio.file.FileSystems;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Iterator;
import java.nio.file.DirectoryStream;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import java.util.ArrayList;
import java.nio.file.Files;
import java.util.function.BiConsumer;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import java.io.IOException;
import net.minecraft.util.FileUtil;
import java.util.function.Consumer;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.server.packs.PackType;
import java.nio.file.Path;
import net.minecraft.server.packs.PackSelectionConfig;
import org.slf4j.Logger;

public class FolderRepositorySource implements RepositorySource
{
    static final Logger LOGGER;
    private static final PackSelectionConfig DISCOVERED_PACK_SELECTION_CONFIG;
    private final Path folder;
    private final PackType packType;
    private final PackSource packSource;
    private final DirectoryValidator validator;
    
    public FolderRepositorySource(final Path folder, final PackType packType, final PackSource packSource, final DirectoryValidator validator) {
        this.folder = folder;
        this.packType = packType;
        this.packSource = packSource;
        this.validator = validator;
    }
    
    private static String nameFromPath(final Path path) {
        return path.getFileName().toString();
    }
    
    @Override
    public void loadPacks(final Consumer<Pack> onLoad) {
        try {
            FileUtil.createDirectoriesSafe(this.folder);
            discoverPacks(this.folder, this.validator, (path, resources) -> {
                final PackLocationInfo packLocationInfo = this.createDiscoveredFilePackInfo(path);
                final Pack metaAndCreate = Pack.readMetaAndCreate(packLocationInfo, resources, this.packType, FolderRepositorySource.DISCOVERED_PACK_SELECTION_CONFIG);
                if (metaAndCreate != null) {
                    onLoad.accept(metaAndCreate);
                }
            });
        }
        catch (final IOException var3) {
            FolderRepositorySource.LOGGER.warn("Failed to list packs in {}", this.folder, var3);
        }
    }
    
    private PackLocationInfo createDiscoveredFilePackInfo(final Path path) {
        final String string = nameFromPath(path);
        return new PackLocationInfo("file/" + string, (Component)Component.literal(string), this.packSource, Optional.empty());
    }
    
    public static void discoverPacks(final Path folder, final DirectoryValidator validator, final BiConsumer<Path, Pack.ResourcesSupplier> output) throws IOException {
        final FolderPackDetector folderPackDetector = new FolderPackDetector(validator);
        try (final DirectoryStream<Path> directoryStream = Files.newDirectoryStream(folder)) {
            for (final Path path : directoryStream) {
                try {
                    final List<ForbiddenSymlinkInfo> list = new ArrayList<ForbiddenSymlinkInfo>();
                    final Pack.ResourcesSupplier resourcesSupplier = folderPackDetector.detectPackResources(path, list);
                    if (!list.isEmpty()) {
                        FolderRepositorySource.LOGGER.warn("Ignoring potential pack entry: {}", ContentValidationException.getMessage(path, list));
                    }
                    else if (resourcesSupplier != null) {
                        output.accept(path, resourcesSupplier);
                    }
                    else {
                        FolderRepositorySource.LOGGER.info("Found non-pack entry '{}', ignoring", path);
                    }
                }
                catch (final IOException var10) {
                    FolderRepositorySource.LOGGER.warn("Failed to read properties of '{}', ignoring", path, var10);
                }
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DISCOVERED_PACK_SELECTION_CONFIG = new PackSelectionConfig(false, Pack.Position.TOP, false);
    }
    
    public static class FolderPackDetector extends PackDetector<Pack.ResourcesSupplier>
    {
        public FolderPackDetector(final DirectoryValidator validator) {
            super(validator);
        }
        
        @Override
        protected Pack.ResourcesSupplier createZipPack(final Path path) {
            final FileSystem fileSystem = path.getFileSystem();
            if (fileSystem != FileSystems.getDefault() && !(fileSystem instanceof LinkFileSystem)) {
                FolderRepositorySource.LOGGER.info("Can't open pack archive at {}", path);
                return null;
            }
            return new FilePackResources.FileResourcesSupplier(path);
        }
        
        @Override
        protected Pack.ResourcesSupplier createDirectoryPack(final Path path) {
            return new PathPackResources.PathResourcesSupplier(path);
        }
    }
}
