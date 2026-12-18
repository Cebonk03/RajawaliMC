// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.resources.ResourceKey;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.HolderSet;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.util.RandomSource;
import com.universeprojects.util.secureseed.WorldgenCryptoRandom;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.config.UniverseConfig;
import com.google.common.base.Stopwatch;
import net.minecraft.util.Util;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.world.level.biome.Biome;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.core.HolderLookup;
import java.util.stream.Stream;
import org.spigotmc.SpigotWorldConfig;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.Structure;
import java.util.Map;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.RandomState;
import org.slf4j.Logger;

public class ChunkGeneratorStructureState
{
    private static final Logger LOGGER;
    private final RandomState randomState;
    private final BiomeSource biomeSource;
    private final long levelSeed;
    private final long concentricRingsSeed;
    private final Map<Structure, List<StructurePlacement>> placementsForStructure;
    private final Map<ConcentricRingsStructurePlacement, CompletableFuture<List<ChunkPos>>> ringPositions;
    private boolean hasGeneratedPositions;
    private final List<Holder<StructureSet>> possibleStructureSets;
    public final SpigotWorldConfig conf;
    
    public static ChunkGeneratorStructureState createForFlat(final RandomState randomState, final long levelSeed, final BiomeSource biomeSource, final Stream<Holder<StructureSet>> structureSets, final SpigotWorldConfig conf) {
        final List<Holder<StructureSet>> list = structureSets.filter(structureSet -> hasBiomesForStructureSet(structureSet.value(), biomeSource)).toList();
        return new ChunkGeneratorStructureState(randomState, biomeSource, levelSeed, 0L, injectSpigot(list, conf), conf);
    }
    
    public static ChunkGeneratorStructureState createForNormal(final RandomState randomState, final long seed, final BiomeSource biomeSource, final HolderLookup<StructureSet> structureSetLookup, final SpigotWorldConfig conf) {
        final List<Holder<StructureSet>> list = structureSetLookup.listElements().filter(structureSet -> hasBiomesForStructureSet(structureSet.value(), biomeSource)).collect(Collectors.toUnmodifiableList());
        return new ChunkGeneratorStructureState(randomState, biomeSource, seed, seed, injectSpigot(list, conf), conf);
    }
    
    private static List<Holder<StructureSet>> injectSpigot(final List<Holder<StructureSet>> list, final SpigotWorldConfig conf) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: invokeinterface java/util/List.stream:()Ljava/util/stream/Stream;
        //     6: aload_1         /* conf */
        //     7: invokedynamic   BootstrapMethod #2, apply:(Lorg/spigotmc/SpigotWorldConfig;)Ljava/util/function/Function;
        //    12: invokeinterface java/util/stream/Stream.map:(Ljava/util/function/Function;)Ljava/util/stream/Stream;
        //    17: invokestatic    java/util/stream/Collectors.toUnmodifiableList:()Ljava/util/stream/Collector;
        //    20: invokeinterface java/util/stream/Stream.collect:(Ljava/util/stream/Collector;)Ljava/lang/Object;
        //    25: checkcast       Ljava/util/List;
        //    28: areturn        
        //    Signature:
        //  (Ljava/util/List<Lnet/minecraft/core/Holder<Lnet/minecraft/world/level/levelgen/structure/StructureSet;>;>;Lorg/spigotmc/SpigotWorldConfig;)Ljava/util/List<Lnet/minecraft/core/Holder<Lnet/minecraft/world/level/levelgen/structure/StructureSet;>;>;
        // 
        // The error that occurred was:
        // 
        // java.lang.NullPointerException: Cannot invoke "com.strobel.assembler.metadata.TypeReference.getSimpleType()" because the return value of "com.strobel.decompiler.ast.Variable.getType()" is null
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.generateNameForVariable(NameVariables.java:252)
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.assignNamesToVariables(NameVariables.java:185)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.nameVariables(AstMethodBodyBuilder.java:1482)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.populateVariables(AstMethodBodyBuilder.java:1411)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:210)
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
    
    private static boolean hasBiomesForStructureSet(final StructureSet structureSet, final BiomeSource biomeSource) {
        final Set<?> possibleBiomes = biomeSource.possibleBiomes();
        for (final StructureSet.StructureSelectionEntry structureHolder : structureSet.structures()) {
            for (final Holder<Biome> biomeHolder : structureHolder.structure().value().biomes()) {
                if (possibleBiomes.contains(biomeHolder)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    private ChunkGeneratorStructureState(final RandomState randomState, final BiomeSource biomeSource, final long levelSeed, final long concentricRingsSeed, final List<Holder<StructureSet>> possibleStructureSets, final SpigotWorldConfig conf) {
        this.placementsForStructure = new Object2ObjectOpenHashMap<Structure, List<StructurePlacement>>();
        this.ringPositions = new Object2ObjectArrayMap<ConcentricRingsStructurePlacement, CompletableFuture<List<ChunkPos>>>();
        this.randomState = randomState;
        this.levelSeed = levelSeed;
        this.biomeSource = biomeSource;
        this.concentricRingsSeed = concentricRingsSeed;
        this.possibleStructureSets = possibleStructureSets;
        this.conf = conf;
    }
    
    public List<Holder<StructureSet>> possibleStructureSets() {
        return this.possibleStructureSets;
    }
    
    private void generatePositions() {
        final Set<Holder<Biome>> set = this.biomeSource.possibleBiomes();
        this.possibleStructureSets().forEach(structureSetHolder -> {
            final StructureSet structureSet = structureSetHolder.value();
            boolean flag = false;
            structureSet.structures().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final StructureSet.StructureSelectionEntry structureSelectionEntry = iterator.next();
                final Structure structure = structureSelectionEntry.structure().value();
                structure.biomes().stream();
                Objects.requireNonNull(set);
                final Stream<Holder<Biome>> stream;
                if (stream.anyMatch(set::contains)) {
                    this.placementsForStructure.computeIfAbsent(structure, key -> new ArrayList()).add(structureSet.placement());
                    flag = true;
                }
            }
            if (flag) {
                final StructurePlacement patt0$temp = structureSet.placement();
                if (patt0$temp instanceof final ConcentricRingsStructurePlacement concentricRingsStructurePlacement) {
                    this.ringPositions.put(concentricRingsStructurePlacement, this.generateRingPositions(structureSetHolder, concentricRingsStructurePlacement));
                }
            }
        });
    }
    
    private CompletableFuture<List<ChunkPos>> generateRingPositions(final Holder<StructureSet> structureSet, final ConcentricRingsStructurePlacement placement) {
        if (placement.count() == 0) {
            return CompletableFuture.completedFuture(List.of());
        }
        final Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
        final int distance = placement.distance();
        final int count = placement.count();
        final List<CompletableFuture<ChunkPos>> list2 = new ArrayList<CompletableFuture<ChunkPos>>(count);
        int spread = placement.spread();
        final HolderSet<Biome> holderSet = placement.preferredBiomes();
        final RandomSource randomSource = UniverseConfig.useSecureSeedLogic ? new WorldgenCryptoRandom(0, 0, Globals.Salt.STRONGHOLDS, 0L) : RandomSource.create();
        if (!UniverseConfig.useSecureSeedLogic) {
            if (this.conf.strongholdSeed != null && structureSet.is(BuiltinStructureSets.STRONGHOLDS)) {
                randomSource.setSeed(this.conf.strongholdSeed);
            }
            else {
                randomSource.setSeed(this.concentricRingsSeed);
            }
        }
        double d = randomSource.nextDouble() * 3.141592653589793 * 2.0;
        int i = 0;
        int i2 = 0;
        for (int i3 = 0; i3 < count; ++i3) {
            final double d2 = 4 * distance + distance * i2 * 6 + (randomSource.nextDouble() - 0.5) * (distance * 2.5);
            final int i4 = (int)Math.round(Math.cos(d) * d2);
            final int i5 = (int)Math.round(Math.sin(d) * d2);
            final RandomSource randomSource2 = randomSource.fork();
            list2.add(CompletableFuture.supplyAsync(() -> {
                final BiomeSource biomeSource = this.biomeSource;
                SectionPos.sectionToBlockCoord(i3, 8);
                SectionPos.sectionToBlockCoord(i4, 8);
                Objects.requireNonNull(holderSet);
                final int x;
                final int y;
                final int z;
                final int radius;
                final Pair<BlockPos, Holder<Biome>> pair = biomeSource.findBiomeHorizontal(x, y, z, radius, holderSet::contains, randomSource1, this.randomState.sampler());
                if (pair != null) {
                    final BlockPos blockPos = pair.getFirst();
                    return new ChunkPos(SectionPos.blockToSectionCoord(blockPos.getX()), SectionPos.blockToSectionCoord(blockPos.getZ()));
                }
                else {
                    return new ChunkPos(i3, i4);
                }
            }, Util.backgroundExecutor().forName("structureRings")));
            d += 6.283185307179586 / spread;
            if (++i == spread) {
                ++i2;
                i = 0;
                spread += 2 * spread / (i2 + 1);
                spread = Math.min(spread, count - i3);
                d += randomSource.nextDouble() * 3.141592653589793 * 2.0;
            }
        }
        return Util.sequence((List<? extends CompletableFuture<Object>>)list2).thenApply(completed -> {
            final double d3 = stopwatch.stop().elapsed(TimeUnit.MILLISECONDS) / 1000.0;
            ChunkGeneratorStructureState.LOGGER.debug("Calculation for {} took {}s", structureSet, d3);
            return completed;
        });
    }
    
    public void ensureStructuresGenerated() {
        if (!this.hasGeneratedPositions) {
            this.generatePositions();
            this.hasGeneratedPositions = true;
        }
    }
    
    public List<ChunkPos> getRingPositionsFor(final ConcentricRingsStructurePlacement placement) {
        this.ensureStructuresGenerated();
        final CompletableFuture<List<ChunkPos>> completableFuture = this.ringPositions.get(placement);
        return (completableFuture != null) ? completableFuture.join() : null;
    }
    
    public List<StructurePlacement> getPlacementsForStructure(final Holder<Structure> structure) {
        this.ensureStructuresGenerated();
        return this.placementsForStructure.getOrDefault(structure.value(), List.of());
    }
    
    public RandomState randomState() {
        return this.randomState;
    }
    
    public boolean hasStructureChunkInRange(final Holder<StructureSet> structureSet, final int x, final int z, final int range) {
        final StructurePlacement structurePlacement = structureSet.value().placement();
        for (int i = x - range; i <= x + range; ++i) {
            for (int i2 = z - range; i2 <= z + range; ++i2) {
                final StructurePlacement structurePlacement2 = structurePlacement;
                final int x2 = i;
                final int z2 = i2;
                ResourceKey<StructureSet> key;
                if (structurePlacement instanceof final KeyedRandomSpreadStructurePlacement keyed) {
                    key = keyed.key;
                }
                else {
                    key = null;
                }
                if (structurePlacement2.isStructureChunk(this, x2, z2, key)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public long getLevelSeed() {
        return this.levelSeed;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public static final class KeyedRandomSpreadStructurePlacement extends RandomSpreadStructurePlacement
    {
        public final ResourceKey<StructureSet> key;
        
        public KeyedRandomSpreadStructurePlacement(final ResourceKey<StructureSet> key, final Vec3i locateOffset, final FrequencyReductionMethod frequencyReductionMethod, final float frequency, final int salt, final Optional<ExclusionZone> exclusionZone, final int spacing, final int separation, final RandomSpreadType spreadType) {
            super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, spacing, separation, spreadType);
            this.key = key;
        }
    }
}
