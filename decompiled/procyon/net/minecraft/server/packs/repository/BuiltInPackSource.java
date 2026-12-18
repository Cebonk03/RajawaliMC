// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.repository;

import com.mojang.logging.LogUtils;
import net.minecraft.server.packs.PackLocationInfo;
import org.apache.commons.lang3.StringUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Function;
import java.util.function.BiConsumer;
import java.util.Objects;
import java.util.HashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackResources;
import java.util.function.Consumer;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.PackType;
import org.slf4j.Logger;

public abstract class BuiltInPackSource implements RepositorySource
{
    private static final Logger LOGGER;
    public static final String VANILLA_ID = "vanilla";
    public static final String TESTS_ID = "tests";
    public static final KnownPack CORE_PACK_INFO;
    private final PackType packType;
    private final VanillaPackResources vanillaPack;
    private final Identifier packDir;
    private final DirectoryValidator validator;
    
    public BuiltInPackSource(final PackType packType, final VanillaPackResources vanillaPack, final Identifier packDir, final DirectoryValidator validator) {
        this.packType = packType;
        this.vanillaPack = vanillaPack;
        this.packDir = packDir;
        this.validator = validator;
    }
    
    @Override
    public void loadPacks(final Consumer<Pack> onLoad) {
        final Pack pack = this.createVanillaPack(this.vanillaPack);
        if (pack != null) {
            onLoad.accept(pack);
        }
        this.listBundledPacks(onLoad);
    }
    
    protected abstract Pack createVanillaPack(final PackResources p0);
    
    protected abstract Component getPackTitle(final String p0);
    
    public VanillaPackResources getVanillaPack() {
        return this.vanillaPack;
    }
    
    private void listBundledPacks(final Consumer<Pack> packConsumer) {
        final HashMap obj;
        final Map<String, Function<String, Pack>> map = obj = new HashMap();
        Objects.requireNonNull(obj);
        this.populatePackList((BiConsumer<String, Function<String, Pack>>)obj::put);
        map.forEach((string, packGetter) -> {
            final Pack pack = packGetter.apply(string);
            if (pack != null) {
                packConsumer.accept(pack);
            }
        });
    }
    
    protected void populatePackList(final BiConsumer<String, Function<String, Pack>> populator) {
        this.vanillaPack.listRawPaths(this.packType, this.packDir, path -> this.discoverPacksInPath(path, populator));
    }
    
    protected void discoverPacksInPath(final Path directoryPath, final BiConsumer<String, Function<String, Pack>> packGetter) {
        if (directoryPath != null && Files.isDirectory(directoryPath, new LinkOption[0])) {
            try {
                FolderRepositorySource.discoverPacks(directoryPath, this.validator, (path, resources) -> packGetter.accept(pathToId(path), string -> this.createBuiltinPack(string, resources, this.getPackTitle(string))));
            }
            catch (final IOException var4) {
                BuiltInPackSource.LOGGER.warn("Failed to discover packs in {}", directoryPath, var4);
            }
        }
    }
    
    private static String pathToId(final Path path) {
        return StringUtils.removeEnd(path.getFileName().toString(), ".zip");
    }
    
    protected abstract Pack createBuiltinPack(final String p0, final Pack.ResourcesSupplier p1, final Component p2);
    
    protected static Pack.ResourcesSupplier fixedResources(final PackResources resources) {
        return new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(final PackLocationInfo location) {
                return resources;
            }
            
            @Override
            public PackResources openFull(final PackLocationInfo location, final Pack.Metadata metadata) {
                return resources;
            }
        };
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CORE_PACK_INFO = KnownPack.vanilla("core");
    }
}
