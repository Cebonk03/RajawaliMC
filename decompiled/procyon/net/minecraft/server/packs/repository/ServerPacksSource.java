// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.repository;

import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import java.nio.file.Path;
import net.minecraft.server.packs.PackResources;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.server.packs.VanillaPackResourcesBuilder;
import net.minecraft.server.packs.VanillaPackResources;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.BuiltInMetadata;
import net.minecraft.server.packs.FeatureFlagsMetadataSection;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;

public class ServerPacksSource extends BuiltInPackSource
{
    private static final PackMetadataSection VERSION_METADATA_SECTION;
    private static final FeatureFlagsMetadataSection FEATURE_FLAGS_METADATA_SECTION;
    private static final BuiltInMetadata BUILT_IN_METADATA;
    private static final PackLocationInfo VANILLA_PACK_INFO;
    private static final PackSelectionConfig VANILLA_SELECTION_CONFIG;
    private static final PackSelectionConfig FEATURE_SELECTION_CONFIG;
    private static final Identifier PACKS_DIR;
    
    public ServerPacksSource(final DirectoryValidator validator) {
        super(PackType.SERVER_DATA, createVanillaPackSource(), ServerPacksSource.PACKS_DIR, validator);
    }
    
    private static PackLocationInfo createBuiltInPackLocation(final String id, final Component title) {
        return new PackLocationInfo(id, title, PackSource.FEATURE, Optional.of(KnownPack.vanilla(id)));
    }
    
    @VisibleForTesting
    public static VanillaPackResources createVanillaPackSource() {
        return new VanillaPackResourcesBuilder().setMetadata(ServerPacksSource.BUILT_IN_METADATA).exposeNamespace("minecraft", "paper").applyDevelopmentConfig().pushJarResources().build(ServerPacksSource.VANILLA_PACK_INFO);
    }
    
    @Override
    protected Component getPackTitle(final String id) {
        return Component.literal(id);
    }
    
    @Override
    protected Pack createVanillaPack(final PackResources resources) {
        return Pack.readMetaAndCreate(ServerPacksSource.VANILLA_PACK_INFO, BuiltInPackSource.fixedResources(resources), PackType.SERVER_DATA, ServerPacksSource.VANILLA_SELECTION_CONFIG);
    }
    
    @Override
    protected Pack createBuiltinPack(final String id, final Pack.ResourcesSupplier resources, final Component title) {
        PackLocationInfo info;
        PackSelectionConfig packConfig;
        if ("paper".equals(id)) {
            info = new PackLocationInfo(id, title, PackSource.BUILT_IN, Optional.empty());
            packConfig = new PackSelectionConfig(true, Pack.Position.TOP, true);
        }
        else {
            info = createBuiltInPackLocation(id, title);
            packConfig = ServerPacksSource.FEATURE_SELECTION_CONFIG;
        }
        return Pack.readMetaAndCreate(info, resources, PackType.SERVER_DATA, packConfig);
    }
    
    public static PackRepository createPackRepository(final Path folder, final DirectoryValidator validator) {
        return new PackRepository(validator, new RepositorySource[] { new ServerPacksSource(validator), new FolderRepositorySource(folder, PackType.SERVER_DATA, PackSource.WORLD, validator) });
    }
    
    public static PackRepository createVanillaTrustedRepository() {
        return new PackRepository(new DirectoryValidator(path -> true), new RepositorySource[] { new ServerPacksSource(new DirectoryValidator(path -> true)) });
    }
    
    public static PackRepository createPackRepository(final LevelStorageSource.LevelStorageAccess level) {
        return createPackRepository(level.getLevelPath(LevelResource.DATAPACK_DIR), level.parent().getWorldDirValidator());
    }
    
    static {
        VERSION_METADATA_SECTION = new PackMetadataSection(Component.translatable("dataPack.vanilla.description"), SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).minorRange());
        FEATURE_FLAGS_METADATA_SECTION = new FeatureFlagsMetadataSection(FeatureFlags.DEFAULT_FLAGS);
        BUILT_IN_METADATA = BuiltInMetadata.of(PackMetadataSection.SERVER_TYPE, ServerPacksSource.VERSION_METADATA_SECTION, FeatureFlagsMetadataSection.TYPE, ServerPacksSource.FEATURE_FLAGS_METADATA_SECTION);
        VANILLA_PACK_INFO = new PackLocationInfo("vanilla", Component.translatable("dataPack.vanilla.name"), PackSource.BUILT_IN, Optional.of(BuiltInPackSource.CORE_PACK_INFO));
        VANILLA_SELECTION_CONFIG = new PackSelectionConfig(false, Pack.Position.BOTTOM, false);
        FEATURE_SELECTION_CONFIG = new PackSelectionConfig(false, Pack.Position.TOP, false);
        PACKS_DIR = Identifier.withDefaultNamespace("datapacks");
    }
}
