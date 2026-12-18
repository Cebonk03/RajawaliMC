// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.commands.Commands;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Registry;
import java.util.List;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.core.HolderLookup;
import java.util.stream.Stream;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import org.slf4j.Logger;

public class WorldLoader
{
    private static final Logger LOGGER;
    
    public static <D, R> CompletableFuture<R> load(final InitConfig initConfig, final WorldDataSupplier<D> worldDataSupplier, final ResultFactory<D, R> resultFactory, final Executor backgroundExecutor, final Executor gameExecutor) {
        try {
            final Pair<WorldDataConfiguration, CloseableResourceManager> pair = initConfig.packConfig.createResourceManager();
            final CloseableResourceManager closeableResourceManager = pair.getSecond();
            final LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess = RegistryLayer.createRegistryAccess();
            final List<Registry.PendingTags<?>> list = TagLoader.loadTagsForExistingRegistries(closeableResourceManager, layeredRegistryAccess.getLayer(RegistryLayer.STATIC), ReloadableRegistrarEvent.Cause.INITIAL);
            final RegistryAccess.Frozen accessForLoading = layeredRegistryAccess.getAccessForLoading(RegistryLayer.WORLDGEN);
            final List<HolderLookup.RegistryLookup<?>> list2 = TagLoader.buildUpdatedLookups(accessForLoading, list);
            final RegistryAccess.Frozen frozen = RegistryDataLoader.load(closeableResourceManager, list2, RegistryDataLoader.WORLDGEN_REGISTRIES);
            final List<HolderLookup.RegistryLookup<?>> list3 = Stream.concat(list2.stream(), (Stream<? extends HolderLookup.RegistryLookup<?>>)frozen.listRegistries()).toList();
            final RegistryAccess.Frozen frozen2 = RegistryDataLoader.load(closeableResourceManager, list3, RegistryDataLoader.DIMENSION_REGISTRIES);
            final WorldDataConfiguration worldDataConfiguration = pair.getFirst();
            final HolderLookup.Provider provider = HolderLookup.Provider.create(list3.stream());
            final DataLoadOutput<D> dataLoadOutput = worldDataSupplier.get(new DataLoadContext(closeableResourceManager, worldDataConfiguration, provider, frozen2));
            final LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess2 = layeredRegistryAccess.replaceFrom(RegistryLayer.WORLDGEN, frozen, dataLoadOutput.finalDimensions);
            return ReloadableServerResources.loadResources(closeableResourceManager, layeredRegistryAccess2, list, worldDataConfiguration.enabledFeatures(), initConfig.commandSelection(), initConfig.functionCompilationPermissions(), backgroundExecutor, gameExecutor).whenComplete((result, exception1) -> {
                if (exception1 != null) {
                    closeableResourceManager.close();
                }
            }).thenApplyAsync(reloadableServerResources -> {
                reloadableServerResources.updateStaticRegistryTags();
                return resultFactory.create(closeableResourceManager, reloadableServerResources, layeredRegistryAccess1, dataLoadOutput.cookie);
            }, gameExecutor);
        }
        catch (final Exception var18) {
            return CompletableFuture.failedFuture(var18);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record DataLoadContext(ResourceManager resources, WorldDataConfiguration dataConfiguration, HolderLookup.Provider datapackWorldgen, RegistryAccess.Frozen datapackDimensions) {}
    
    record DataLoadOutput<D>(D cookie, RegistryAccess.Frozen finalDimensions) {}
    
    record InitConfig(PackConfig packConfig, Commands.CommandSelection commandSelection, PermissionSet functionCompilationPermissions) {}
    
    record PackConfig(PackRepository packRepository, WorldDataConfiguration initialDataConfig, boolean safeMode, boolean initMode) {
        public Pair<WorldDataConfiguration, CloseableResourceManager> createResourceManager() {
            final WorldDataConfiguration worldDataConfiguration = MinecraftServer.configurePackRepository(this.packRepository, this.initialDataConfig, this.initMode, this.safeMode);
            final List<PackResources> list = this.packRepository.openAllSelected();
            final CloseableResourceManager closeableResourceManager = new MultiPackResourceManager(PackType.SERVER_DATA, list);
            return Pair.of(worldDataConfiguration, closeableResourceManager);
        }
    }
    
    @FunctionalInterface
    public interface WorldDataSupplier<D>
    {
        DataLoadOutput<D> get(final DataLoadContext p0);
    }
    
    @FunctionalInterface
    public interface ResultFactory<D, R>
    {
        R create(final CloseableResourceManager p0, final ReloadableServerResources p1, final LayeredRegistryAccess<RegistryLayer> p2, final D p3);
    }
}
