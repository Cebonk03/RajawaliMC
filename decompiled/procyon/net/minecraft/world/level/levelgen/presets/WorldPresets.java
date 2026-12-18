// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.presets;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.Biomes;
import java.util.Map;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import java.util.Objects;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.core.HolderLookup;
import java.util.Optional;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public class WorldPresets
{
    public static final ResourceKey<WorldPreset> NORMAL;
    public static final ResourceKey<WorldPreset> FLAT;
    public static final ResourceKey<WorldPreset> LARGE_BIOMES;
    public static final ResourceKey<WorldPreset> AMPLIFIED;
    public static final ResourceKey<WorldPreset> SINGLE_BIOME_SURFACE;
    public static final ResourceKey<WorldPreset> DEBUG;
    
    public static void bootstrap(final BootstrapContext<WorldPreset> context) {
        new Bootstrap(context).bootstrap();
    }
    
    private static ResourceKey<WorldPreset> register(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<WorldPreset>>)Registries.WORLD_PRESET, Identifier.withDefaultNamespace(name));
    }
    
    public static Optional<ResourceKey<WorldPreset>> fromSettings(final WorldDimensions worldDimensions) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: getstatic       net/minecraft/world/level/dimension/LevelStem.OVERWORLD:Lnet/minecraft/resources/ResourceKey;
        //     4: invokevirtual   net/minecraft/world/level/levelgen/WorldDimensions.get:(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;
        //     7: invokedynamic   BootstrapMethod #0, apply:()Ljava/util/function/Function;
        //    12: invokevirtual   java/util/Optional.flatMap:(Ljava/util/function/Function;)Ljava/util/Optional;
        //    15: areturn        
        //    Signature:
        //  (Lnet/minecraft/world/level/levelgen/WorldDimensions;)Ljava/util/Optional<Lnet/minecraft/resources/ResourceKey<Lnet/minecraft/world/level/levelgen/presets/WorldPreset;>;>;
        // 
        // The error that occurred was:
        // 
        // java.lang.IllegalStateException: Could not infer any expression.
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:382)
        //     at com.strobel.decompiler.ast.TypeAnalysis.run(TypeAnalysis.java:95)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:344)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:42)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:206)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    public static WorldDimensions createNormalWorldDimensions(final HolderLookup.Provider registries) {
        return registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions();
    }
    
    public static LevelStem getNormalOverworld(final HolderLookup.Provider registries) {
        return registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().overworld().orElseThrow();
    }
    
    public static WorldDimensions createFlatWorldDimensions(final HolderLookup.Provider registries) {
        return registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions();
    }
    
    static {
        NORMAL = register("normal");
        FLAT = register("flat");
        LARGE_BIOMES = register("large_biomes");
        AMPLIFIED = register("amplified");
        SINGLE_BIOME_SURFACE = register("single_biome_surface");
        DEBUG = register("debug_all_block_states");
    }
    
    static class Bootstrap
    {
        private final BootstrapContext<WorldPreset> context;
        private final HolderGetter<NoiseGeneratorSettings> noiseSettings;
        private final HolderGetter<Biome> biomes;
        private final HolderGetter<PlacedFeature> placedFeatures;
        private final HolderGetter<StructureSet> structureSets;
        private final HolderGetter<MultiNoiseBiomeSourceParameterList> multiNoiseBiomeSourceParameterLists;
        private final Holder<DimensionType> overworldDimensionType;
        private final LevelStem netherStem;
        private final LevelStem endStem;
        
        Bootstrap(final BootstrapContext<WorldPreset> context) {
            this.context = context;
            final HolderGetter<DimensionType> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends DimensionType>>)Registries.DIMENSION_TYPE);
            this.noiseSettings = context.lookup((ResourceKey<? extends Registry<? extends NoiseGeneratorSettings>>)Registries.NOISE_SETTINGS);
            this.biomes = context.lookup((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME);
            this.placedFeatures = context.lookup((ResourceKey<? extends Registry<? extends PlacedFeature>>)Registries.PLACED_FEATURE);
            this.structureSets = context.lookup((ResourceKey<? extends Registry<? extends StructureSet>>)Registries.STRUCTURE_SET);
            this.multiNoiseBiomeSourceParameterLists = context.lookup((ResourceKey<? extends Registry<? extends MultiNoiseBiomeSourceParameterList>>)Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);
            this.overworldDimensionType = holderGetter.getOrThrow(BuiltinDimensionTypes.OVERWORLD);
            final Holder<DimensionType> orThrow = holderGetter.getOrThrow(BuiltinDimensionTypes.NETHER);
            final Holder<NoiseGeneratorSettings> orThrow2 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.NETHER);
            final Holder.Reference<MultiNoiseBiomeSourceParameterList> orThrow3 = this.multiNoiseBiomeSourceParameterLists.getOrThrow(MultiNoiseBiomeSourceParameterLists.NETHER);
            this.netherStem = new LevelStem(orThrow, new NoiseBasedChunkGenerator(MultiNoiseBiomeSource.createFromPreset(orThrow3), orThrow2));
            final Holder<DimensionType> orThrow4 = holderGetter.getOrThrow(BuiltinDimensionTypes.END);
            final Holder<NoiseGeneratorSettings> orThrow5 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.END);
            this.endStem = new LevelStem(orThrow4, new NoiseBasedChunkGenerator(TheEndBiomeSource.create(this.biomes), orThrow5));
        }
        
        private LevelStem makeOverworld(final ChunkGenerator generator) {
            return new LevelStem(this.overworldDimensionType, generator);
        }
        
        private LevelStem makeNoiseBasedOverworld(final BiomeSource biomeSource, final Holder<NoiseGeneratorSettings> settings) {
            return this.makeOverworld(new NoiseBasedChunkGenerator(biomeSource, settings));
        }
        
        private WorldPreset createPresetWithCustomOverworld(final LevelStem overworldStem) {
            return new WorldPreset(Map.of(LevelStem.OVERWORLD, overworldStem, LevelStem.NETHER, this.netherStem, LevelStem.END, this.endStem));
        }
        
        private void registerCustomOverworldPreset(final ResourceKey<WorldPreset> dimensionKey, final LevelStem levelStem) {
            this.context.register(dimensionKey, this.createPresetWithCustomOverworld(levelStem));
        }
        
        private void registerOverworlds(final BiomeSource biomeSource) {
            final Holder<NoiseGeneratorSettings> orThrow = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
            this.registerCustomOverworldPreset(WorldPresets.NORMAL, this.makeNoiseBasedOverworld(biomeSource, orThrow));
            final Holder<NoiseGeneratorSettings> orThrow2 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.LARGE_BIOMES);
            this.registerCustomOverworldPreset(WorldPresets.LARGE_BIOMES, this.makeNoiseBasedOverworld(biomeSource, orThrow2));
            final Holder<NoiseGeneratorSettings> orThrow3 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.AMPLIFIED);
            this.registerCustomOverworldPreset(WorldPresets.AMPLIFIED, this.makeNoiseBasedOverworld(biomeSource, orThrow3));
        }
        
        public void bootstrap() {
            final Holder.Reference<MultiNoiseBiomeSourceParameterList> orThrow = this.multiNoiseBiomeSourceParameterLists.getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD);
            this.registerOverworlds(MultiNoiseBiomeSource.createFromPreset(orThrow));
            final Holder<NoiseGeneratorSettings> orThrow2 = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
            final Holder.Reference<Biome> orThrow3 = this.biomes.getOrThrow(Biomes.PLAINS);
            this.registerCustomOverworldPreset(WorldPresets.SINGLE_BIOME_SURFACE, this.makeNoiseBasedOverworld(new FixedBiomeSource(orThrow3), orThrow2));
            this.registerCustomOverworldPreset(WorldPresets.FLAT, this.makeOverworld(new FlatLevelSource(FlatLevelGeneratorSettings.getDefault(this.biomes, this.structureSets, this.placedFeatures))));
            this.registerCustomOverworldPreset(WorldPresets.DEBUG, this.makeOverworld(new DebugLevelSource(orThrow3)));
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_3
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_3.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_3.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_3.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_3.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_3.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), FlatLevelSource.class, DebugLevelSource.class, NoiseBasedChunkGenerator.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_3.fence = 1;
                ProcyonInvokeDynamicHelper_3.handle = handle;
                ProcyonInvokeDynamicHelper_3.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_3.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
