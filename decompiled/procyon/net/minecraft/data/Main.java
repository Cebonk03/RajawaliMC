// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data;

import net.minecraft.data.tags.TradeRebalanceEnchantmentTagsProvider;
import net.minecraft.data.loot.packs.TradeRebalanceLootTableProvider;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.network.chat.Component;
import java.util.function.Function;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.registries.TradeRebalanceRegistries;
import net.minecraft.server.jsonrpc.dataprovider.JsonRpcApiSchema;
import net.minecraft.data.info.DatapackStructureReport;
import net.minecraft.data.info.PacketReport;
import net.minecraft.data.info.RegistryDumpReport;
import net.minecraft.data.info.CommandsReport;
import net.minecraft.data.info.BlockListReport;
import net.minecraft.data.info.ItemListReport;
import net.minecraft.data.info.BiomeParametersDumpReport;
import net.minecraft.data.structures.NbtToSnbt;
import net.minecraft.data.tags.TimelineTagsProvider;
import net.minecraft.data.tags.VanillaEnchantmentTagsProvider;
import net.minecraft.data.tags.WorldPresetTagsProvider;
import net.minecraft.data.tags.PoiTypeTagsProvider;
import net.minecraft.data.tags.PaintingVariantTagsProvider;
import net.minecraft.data.tags.InstrumentTagsProvider;
import net.minecraft.data.tags.GameEventTagsProvider;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.data.tags.FlatLevelGeneratorPresetTagsProvider;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.data.tags.DialogTagsProvider;
import net.minecraft.data.tags.DamageTypeTagsProvider;
import net.minecraft.data.tags.StructureTagsProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.data.tags.BannerPatternTagsProvider;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.data.tags.VanillaItemTagsProvider;
import net.minecraft.world.item.Item;
import net.minecraft.data.tags.VanillaBlockTagsProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.data.recipes.packs.VanillaRecipeProvider;
import net.minecraft.data.loot.packs.VanillaLootTableProvider;
import net.minecraft.data.advancements.packs.VanillaAdvancementProvider;
import net.minecraft.data.registries.RegistriesDatapackGenerator;
import java.util.concurrent.Executor;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.data.structures.StructureUpdater;
import net.minecraft.data.structures.SnbtToNbt;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import net.minecraft.obfuscate.DontObfuscate;
import net.minecraft.SuppressForbidden;
import java.io.IOException;
import java.util.Collection;
import java.nio.file.Path;
import joptsimple.OptionSet;
import java.io.OutputStream;
import net.minecraft.util.Util;
import java.nio.file.Paths;
import joptsimple.OptionSpec;
import joptsimple.OptionParser;
import net.minecraft.SharedConstants;

public class Main
{
    @SuppressForbidden(reason = "System.out needed before bootstrap")
    @DontObfuscate
    public static void main(final String[] args) throws IOException {
        SharedConstants.tryDetectVersion();
        final OptionParser optionParser = new OptionParser();
        final OptionSpec<Void> optionSpec = optionParser.accepts("help", "Show the help menu").forHelp();
        final OptionSpec<Void> optionSpec2 = optionParser.accepts("server", "Include server generators");
        final OptionSpec<Void> optionSpec3 = optionParser.accepts("dev", "Include development tools");
        final OptionSpec<Void> optionSpec4 = optionParser.accepts("reports", "Include data reports");
        optionParser.accepts("validate", "Validate inputs");
        final OptionSpec<Void> optionSpec5 = optionParser.accepts("all", "Include all generators");
        final OptionSpec<String> optionSpec6 = optionParser.accepts("output", "Output folder").withRequiredArg().defaultsTo("generated", new String[0]);
        final OptionSpec<String> optionSpec7 = optionParser.accepts("input", "Input folder").withRequiredArg();
        final OptionSet optionSet = optionParser.parse(args);
        if (!optionSet.has(optionSpec) && optionSet.hasOptions()) {
            final Path path = Paths.get(optionSpec6.value(optionSet), new String[0]);
            final boolean hasOptionSpec = optionSet.has(optionSpec5);
            final boolean flag = hasOptionSpec || optionSet.has(optionSpec2);
            final boolean flag2 = hasOptionSpec || optionSet.has(optionSpec3);
            final boolean flag3 = hasOptionSpec || optionSet.has(optionSpec4);
            final Collection<Path> collection = (Collection<Path>)optionSet.valuesOf(optionSpec7).stream().map(string -> Paths.get(string, new String[0])).toList();
            final DataGenerator dataGenerator = new DataGenerator(path, SharedConstants.getCurrentVersion(), true);
            addServerProviders(dataGenerator, collection, flag, flag2, flag3);
            dataGenerator.run();
            Util.shutdownExecutors();
        }
        else {
            optionParser.printHelpOn(System.out);
        }
    }
    
    private static <T extends DataProvider> DataProvider.Factory<T> bindRegistries(final BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T> tagProviderFactory, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        return (DataProvider.Factory<T>)(output -> tagProviderFactory.apply(output, lookupProvider));
    }
    
    public static void addServerProviders(final DataGenerator dataGenerator, final Collection<Path> paths, final boolean server, final boolean dev, final boolean reports) {
        final DataGenerator.PackGenerator vanillaPack = dataGenerator.getVanillaPack(server);
        vanillaPack.addProvider(output -> new SnbtToNbt(output, paths).addFilter(new StructureUpdater()));
        final CompletableFuture<HolderLookup.Provider> completableFuture = CompletableFuture.supplyAsync(VanillaRegistries::createLookup, Util.backgroundExecutor());
        DataGenerator.PackGenerator vanillaPack2 = dataGenerator.getVanillaPack(server);
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)RegistriesDatapackGenerator::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)VanillaAdvancementProvider::create, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)VanillaLootTableProvider::create, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)VanillaRecipeProvider.Runner::new, completableFuture));
        final TagsProvider<Block> tagsProvider = vanillaPack2.addProvider((DataProvider.Factory<TagsProvider<Block>>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)VanillaBlockTagsProvider::new, completableFuture));
        final TagsProvider<Item> tagsProvider2 = vanillaPack2.addProvider((DataProvider.Factory<TagsProvider<Item>>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)VanillaItemTagsProvider::new, completableFuture));
        final TagsProvider<Biome> tagsProvider3 = vanillaPack2.addProvider((DataProvider.Factory<TagsProvider<Biome>>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)BiomeTagsProvider::new, completableFuture));
        final TagsProvider<BannerPattern> tagsProvider4 = vanillaPack2.addProvider((DataProvider.Factory<TagsProvider<BannerPattern>>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)BannerPatternTagsProvider::new, completableFuture));
        final TagsProvider<Structure> tagsProvider5 = vanillaPack2.addProvider((DataProvider.Factory<TagsProvider<Structure>>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)StructureTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)DamageTypeTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)DialogTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)EntityTypeTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)FlatLevelGeneratorPresetTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)FluidTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)GameEventTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)InstrumentTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)PaintingVariantTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)PoiTypeTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)WorldPresetTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)VanillaEnchantmentTagsProvider::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)TimelineTagsProvider::new, completableFuture));
        vanillaPack2 = dataGenerator.getVanillaPack(dev);
        vanillaPack2.addProvider(output -> new NbtToSnbt(output, paths));
        vanillaPack2 = dataGenerator.getVanillaPack(reports);
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)BiomeParametersDumpReport::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)ItemListReport::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)BlockListReport::new, completableFuture));
        vanillaPack2.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)CommandsReport::new, completableFuture));
        vanillaPack2.addProvider(RegistryDumpReport::new);
        vanillaPack2.addProvider(PacketReport::new);
        vanillaPack2.addProvider(DatapackStructureReport::new);
        vanillaPack2.addProvider(JsonRpcApiSchema::new);
        final CompletableFuture<RegistrySetBuilder.PatchedRegistries> completableFuture2 = TradeRebalanceRegistries.createLookup(completableFuture);
        final CompletableFuture<HolderLookup.Provider> completableFuture3 = completableFuture2.thenApply((Function<? super RegistrySetBuilder.PatchedRegistries, ? extends HolderLookup.Provider>)RegistrySetBuilder.PatchedRegistries::patches);
        final DataGenerator.PackGenerator builtinDatapack = dataGenerator.getBuiltinDatapack(server, "trade_rebalance");
        builtinDatapack.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)RegistriesDatapackGenerator::new, completableFuture3));
        builtinDatapack.addProvider(output -> PackMetadataGenerator.forFeaturePack(output, Component.translatable("dataPack.trade_rebalance.description"), FeatureFlagSet.of(FeatureFlags.TRADE_REBALANCE)));
        builtinDatapack.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)TradeRebalanceLootTableProvider::create, completableFuture));
        builtinDatapack.addProvider((DataProvider.Factory<DataProvider>)bindRegistries((BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T>)TradeRebalanceEnchantmentTagsProvider::new, completableFuture));
        vanillaPack2 = dataGenerator.getBuiltinDatapack(server, "redstone_experiments");
        vanillaPack2.addProvider(output -> PackMetadataGenerator.forFeaturePack(output, Component.translatable("dataPack.redstone_experiments.description"), FeatureFlagSet.of(FeatureFlags.REDSTONE_EXPERIMENTS)));
        vanillaPack2 = dataGenerator.getBuiltinDatapack(server, "minecart_improvements");
        vanillaPack2.addProvider(output -> PackMetadataGenerator.forFeaturePack(output, Component.translatable("dataPack.minecart_improvements.description"), FeatureFlagSet.of(FeatureFlags.MINECART_IMPROVEMENTS)));
    }
}
