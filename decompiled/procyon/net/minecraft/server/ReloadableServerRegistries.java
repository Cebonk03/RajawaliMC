// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.LootTable;
import java.util.Optional;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.util.ProblemReporter;
import java.util.stream.Stream;
import java.util.Map;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import io.papermc.paper.registry.PaperRegistryListenerManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.resources.Identifier;
import java.util.HashMap;
import io.papermc.paper.registry.PaperRegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.MappedRegistry;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.WritableRegistry;
import net.minecraft.util.Util;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.storage.loot.LootDataType;
import io.papermc.paper.registry.data.util.Conversions;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.TagLoader;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.core.Registry;
import java.util.List;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.RegistrationInfo;
import org.slf4j.Logger;

public class ReloadableServerRegistries
{
    private static final Logger LOGGER;
    private static final RegistrationInfo DEFAULT_REGISTRATION_INFO;
    
    public static CompletableFuture<LoadResult> reload(final LayeredRegistryAccess<RegistryLayer> registryAccess, final List<Registry.PendingTags<?>> postponedTags, final ResourceManager resourceManager, final Executor backgroundExecutor) {
        final List<HolderLookup.RegistryLookup<?>> list = TagLoader.buildUpdatedLookups(registryAccess.getAccessForLoading(RegistryLayer.RELOADABLE), postponedTags);
        final HolderLookup.Provider provider = HolderLookup.Provider.create(list.stream());
        final RegistryOps<JsonElement> registryOps = provider.createSerializationContext((DynamicOps<JsonElement>)JsonOps.INSTANCE);
        final Conversions conversions = new Conversions(registryOps.lookupProvider);
        final List<CompletableFuture<WritableRegistry<?>>> list2 = LootDataType.values().map(lootDataType -> scheduleRegistryLoad((LootDataType<Object>)lootDataType, registryOps, resourceManager, backgroundExecutor, conversions)).toList();
        final CompletableFuture<List<WritableRegistry<?>>> completableFuture = Util.sequence((List<? extends CompletableFuture<WritableRegistry<?>>>)list2);
        return completableFuture.thenApplyAsync(list2 -> createAndValidateFullContext(registryAccess, provider, list2), backgroundExecutor);
    }
    
    private static <T> CompletableFuture<WritableRegistry<?>> scheduleRegistryLoad(final LootDataType<T> lootDataType, final RegistryOps<JsonElement> ops, final ResourceManager resourceManager, final Executor backgroundExecutor, final Conversions conversions) {
        return (CompletableFuture<WritableRegistry<?>>)CompletableFuture.supplyAsync(() -> {
            final WritableRegistry<Object> writableRegistry = new MappedRegistry<Object>(lootDataType.registryKey(), Lifecycle.experimental());
            PaperRegistryAccess.instance().registerReloadableRegistry(writableRegistry);
            final Map<Identifier, Object> map = new HashMap<Identifier, Object>();
            SimpleJsonResourceReloadListener.scanDirectory(resourceManager, lootDataType.registryKey(), ops, lootDataType.codec(), map);
            map.forEach((identifier, object) -> PaperRegistryListenerManager.INSTANCE.registerWithListeners(writableRegistry, ResourceKey.create((ResourceKey<? extends Registry<Object>>)lootDataType.registryKey(), identifier), object, ReloadableServerRegistries.DEFAULT_REGISTRATION_INFO, conversions));
            TagLoader.loadTagsForRegistry(resourceManager, writableRegistry, ReloadableRegistrarEvent.Cause.RELOAD);
            return writableRegistry;
        }, backgroundExecutor);
    }
    
    private static LoadResult createAndValidateFullContext(final LayeredRegistryAccess<RegistryLayer> registryAccess, final HolderLookup.Provider provider, final List<WritableRegistry<?>> registries) {
        final LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess = createUpdatedRegistries(registryAccess, registries);
        final HolderLookup.Provider provider2 = concatenateLookups(provider, layeredRegistryAccess.getLayer(RegistryLayer.RELOADABLE));
        validateLootRegistries(provider2);
        return new LoadResult(layeredRegistryAccess, provider2);
    }
    
    private static HolderLookup.Provider concatenateLookups(final HolderLookup.Provider lookup1, final HolderLookup.Provider lookup2) {
        return HolderLookup.Provider.create(Stream.concat((Stream<? extends HolderLookup.RegistryLookup<?>>)lookup1.listRegistries(), (Stream<? extends HolderLookup.RegistryLookup<?>>)lookup2.listRegistries()));
    }
    
    private static void validateLootRegistries(final HolderLookup.Provider registries) {
        final ProblemReporter.Collector collector = new ProblemReporter.Collector();
        final ValidationContext validationContext = new ValidationContext(collector, LootContextParamSets.ALL_PARAMS, registries);
        LootDataType.values().forEach(lootDataType -> validateRegistry(validationContext, (LootDataType<Object>)lootDataType, registries));
        collector.forEach((string, problem) -> ReloadableServerRegistries.LOGGER.warn("Found loot table element validation problem in {}: {}", string, problem.description()));
    }
    
    private static LayeredRegistryAccess<RegistryLayer> createUpdatedRegistries(final LayeredRegistryAccess<RegistryLayer> registryAccess, final List<WritableRegistry<?>> registries) {
        return registryAccess.replaceFrom(RegistryLayer.RELOADABLE, new RegistryAccess.ImmutableRegistryAccess(registries).freeze());
    }
    
    private static <T> void validateRegistry(final ValidationContext context, final LootDataType<T> lootDataType, final HolderLookup.Provider registries) {
        final HolderLookup<T> holderLookup = (HolderLookup<T>)registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)lootDataType.registryKey());
        holderLookup.listElements().forEach(reference -> lootDataType.runValidation(context, reference.key(), reference.value()));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DEFAULT_REGISTRATION_INFO = new RegistrationInfo(Optional.empty(), Lifecycle.experimental());
    }
    
    public static class Holder
    {
        private final HolderLookup.Provider registries;
        
        public Holder(final HolderLookup.Provider registries) {
            this.registries = registries;
        }
        
        public HolderLookup.Provider lookup() {
            return this.registries;
        }
        
        public LootTable getLootTable(final ResourceKey<LootTable> lootTableKey) {
            return this.registries.lookup((ResourceKey<? extends Registry<?>>)Registries.LOOT_TABLE).flatMap(registryLookup -> registryLookup.get(lootTableKey)).map((Function<? super Object, ? extends LootTable>)net.minecraft.core.Holder::value).orElse(LootTable.EMPTY);
        }
    }
    
    record LoadResult(LayeredRegistryAccess<RegistryLayer> layers, HolderLookup.Provider lookupWithUpdatedTags) {}
}
