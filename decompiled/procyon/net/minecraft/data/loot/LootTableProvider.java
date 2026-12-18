// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.loot;

import net.minecraft.util.context.ContextKeySet;
import java.util.function.Function;
import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletionStage;
import net.minecraft.core.Holder;
import java.nio.file.Path;
import com.google.common.collect.UnmodifiableIterator;
import net.minecraft.core.HolderGetter;
import java.util.Map;
import net.minecraft.core.WritableRegistry;
import com.google.common.collect.Sets;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.ProblemReporter;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.util.Util;
import net.minecraft.world.RandomSequence;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.RandomSupport;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.MappedRegistry;
import com.mojang.serialization.Lifecycle;
import net.minecraft.data.CachedOutput;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import java.util.Set;
import net.minecraft.data.PackOutput;
import org.slf4j.Logger;
import net.minecraft.data.DataProvider;

public class LootTableProvider implements DataProvider
{
    private static final Logger LOGGER;
    private final PackOutput.PathProvider pathProvider;
    private final Set<ResourceKey<LootTable>> requiredTables;
    private final List<SubProviderEntry> subProviders;
    private final CompletableFuture<HolderLookup.Provider> registries;
    
    public LootTableProvider(final PackOutput output, final Set<ResourceKey<LootTable>> requiredTables, final List<SubProviderEntry> subProviders, final CompletableFuture<HolderLookup.Provider> registries) {
        this.pathProvider = output.createRegistryElementsPathProvider(Registries.LOOT_TABLE);
        this.subProviders = subProviders;
        this.requiredTables = requiredTables;
        this.registries = registries;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        return this.registries.thenCompose(provider -> this.run(output, provider));
    }
    
    private CompletableFuture<?> run(final CachedOutput output, final HolderLookup.Provider provider) {
        final WritableRegistry<LootTable> writableRegistry = new MappedRegistry<LootTable>(Registries.LOOT_TABLE, Lifecycle.experimental());
        final Map<RandomSupport.Seed128bit, Identifier> map = new Object2ObjectOpenHashMap<RandomSupport.Seed128bit, Identifier>();
        this.subProviders.forEach(subProviderEntry -> subProviderEntry.provider().apply(provider).generate((resourceKey1, builder) -> {
            final Identifier identifier = sequenceIdForLootTable(resourceKey1);
            final Identifier identifier2 = map.put(RandomSequence.seedForKey(identifier), identifier);
            if (identifier2 != null) {
                Util.logAndPauseIfInIde("Loot table random sequence seed collision on " + String.valueOf(identifier2) + " and " + String.valueOf(resourceKey1.identifier()));
            }
            builder.setRandomSequence(identifier);
            final LootTable lootTable = builder.setParamSet(subProviderEntry.paramSet).build();
            writableRegistry.register(resourceKey1, lootTable, RegistrationInfo.BUILT_IN);
        }));
        writableRegistry.freeze();
        final ProblemReporter.Collector collector = new ProblemReporter.Collector();
        final HolderGetter.Provider frozen = new RegistryAccess.ImmutableRegistryAccess(List.of(writableRegistry)).freeze();
        final ValidationContext validationContext = new ValidationContext(collector, LootContextParamSets.ALL_PARAMS, frozen);
        for (final ResourceKey<LootTable> resourceKey : Sets.difference(this.requiredTables, writableRegistry.registryKeySet())) {
            collector.report(new MissingTableProblem(resourceKey));
        }
        writableRegistry.listElements().forEach(reference -> reference.value().validate(validationContext.setContextKeySet(reference.value().getParamSet()).enterElement(new ProblemReporter.RootElementPathElement(reference.key()), reference.key())));
        if (!collector.isEmpty()) {
            collector.forEach((string, problem) -> LootTableProvider.LOGGER.warn("Found validation problem in {}: {}", string, problem.description()));
            throw new IllegalStateException("Failed to validate loot tables, see logs");
        }
        return CompletableFuture.allOf((CompletableFuture<?>[])writableRegistry.entrySet().stream().map(entry -> {
            final ResourceKey<LootTable> resourceKey2 = entry.getKey();
            final LootTable lootTable2 = entry.getValue();
            final Path path = this.pathProvider.json(resourceKey2.identifier());
            return DataProvider.saveStable(output, provider, LootTable.DIRECT_CODEC, lootTable2, path);
        }).toArray(CompletableFuture[]::new));
    }
    
    private static Identifier sequenceIdForLootTable(final ResourceKey<LootTable> lootTable) {
        return lootTable.identifier();
    }
    
    @Override
    public final String getName() {
        return "Loot Tables";
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record MissingTableProblem(ResourceKey<LootTable> id) implements ProblemReporter.Problem {
        @Override
        public String description() {
            return "Missing built-in table: " + String.valueOf(this.id.identifier());
        }
    }
    
    record SubProviderEntry(Function<HolderLookup.Provider, LootTableSubProvider> provider, ContextKeySet paramSet) {}
}
