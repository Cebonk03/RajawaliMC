/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk;

import com.google.common.base.Stopwatch;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.util.secureseed.WorldgenCryptoRandom;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spigotmc.SpigotWorldConfig;

public class ChunkGeneratorStructureState {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final RandomState randomState;
    private final BiomeSource biomeSource;
    private final long levelSeed;
    private final long concentricRingsSeed;
    private final Map<Structure, List<StructurePlacement>> placementsForStructure = new Object2ObjectOpenHashMap<Structure, List<StructurePlacement>>();
    private final Map<ConcentricRingsStructurePlacement, CompletableFuture<List<ChunkPos>>> ringPositions = new Object2ObjectArrayMap<ConcentricRingsStructurePlacement, CompletableFuture<List<ChunkPos>>>();
    private boolean hasGeneratedPositions;
    private final List<Holder<StructureSet>> possibleStructureSets;
    public final SpigotWorldConfig conf;
    private static transient /* synthetic */ String IXkHLzLKHE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static ChunkGeneratorStructureState createForFlat(RandomState randomState, long levelSeed, BiomeSource biomeSource, Stream<Holder<StructureSet>> structureSets, SpigotWorldConfig conf) {
        List<Holder<StructureSet>> list = structureSets.filter(structureSet -> ChunkGeneratorStructureState.hasBiomesForStructureSet((StructureSet)structureSet.value(), biomeSource)).toList();
        return new ChunkGeneratorStructureState(randomState, biomeSource, levelSeed, 0L, ChunkGeneratorStructureState.injectSpigot(list, conf), conf);
    }

    public static ChunkGeneratorStructureState createForNormal(RandomState randomState, long seed, BiomeSource biomeSource, HolderLookup<StructureSet> structureSetLookup, SpigotWorldConfig conf) {
        List<Holder<StructureSet>> list = structureSetLookup.listElements().filter(structureSet -> ChunkGeneratorStructureState.hasBiomesForStructureSet((StructureSet)structureSet.value(), biomeSource)).collect(Collectors.toUnmodifiableList());
        return new ChunkGeneratorStructureState(randomState, biomeSource, seed, seed, ChunkGeneratorStructureState.injectSpigot(list, conf), conf);
    }

    private static List<Holder<StructureSet>> injectSpigot(List<Holder<StructureSet>> list, SpigotWorldConfig conf) {
        return list.stream().map(holder -> {
            StructureSet structureset = holder.value();
            StructurePlacement patt0$temp = structureset.placement();
            if (!(patt0$temp instanceof RandomSpreadStructurePlacement)) return holder;
            RandomSpreadStructurePlacement randomConfig = (RandomSpreadStructurePlacement)patt0$temp;
            if (!holder.unwrapKey().orElseThrow().identifier().getNamespace().equals("minecraft")) return holder;
            String name = holder.unwrapKey().orElseThrow().identifier().getPath();
            int seed = randomConfig.salt;
            switch (name) {
                case "desert_pyramids": {
                    seed = conf.desertSeed;
                    break;
                }
                case "end_cities": {
                    seed = conf.endCitySeed;
                    break;
                }
                case "nether_complexes": {
                    seed = conf.netherSeed;
                    break;
                }
                case "igloos": {
                    seed = conf.iglooSeed;
                    break;
                }
                case "jungle_temples": {
                    seed = conf.jungleSeed;
                    break;
                }
                case "woodland_mansions": {
                    seed = conf.mansionSeed;
                    break;
                }
                case "ocean_monuments": {
                    seed = conf.monumentSeed;
                    break;
                }
                case "nether_fossils": {
                    seed = conf.fossilSeed;
                    break;
                }
                case "ocean_ruins": {
                    seed = conf.oceanSeed;
                    break;
                }
                case "pillager_outposts": {
                    seed = conf.outpostSeed;
                    break;
                }
                case "ruined_portals": {
                    seed = conf.portalSeed;
                    break;
                }
                case "shipwrecks": {
                    seed = conf.shipwreckSeed;
                    break;
                }
                case "swamp_huts": {
                    seed = conf.swampSeed;
                    break;
                }
                case "villages": {
                    seed = conf.villageSeed;
                    break;
                }
                case "ancient_cities": {
                    seed = conf.ancientCitySeed;
                    break;
                }
                case "trail_ruins": {
                    seed = conf.trailRuinsSeed;
                    break;
                }
                case "trial_chambers": {
                    seed = conf.trialChambersSeed;
                }
            }
            structureset = new StructureSet(structureset.structures(), (StructurePlacement)new KeyedRandomSpreadStructurePlacement(holder.unwrapKey().orElseThrow(), randomConfig.locateOffset, randomConfig.frequencyReductionMethod, randomConfig.frequency, seed, randomConfig.exclusionZone, randomConfig.spacing(), randomConfig.separation(), randomConfig.spreadType()));
            return Holder.direct(structureset);
        }).collect(Collectors.toUnmodifiableList());
    }

    private static boolean hasBiomesForStructureSet(StructureSet structureSet, BiomeSource biomeSource) {
        Set<Holder<Biome>> possibleBiomes = biomeSource.possibleBiomes();
        for (StructureSet.StructureSelectionEntry structureHolder : structureSet.structures()) {
            for (Holder holder : structureHolder.structure().value().biomes()) {
                if (!possibleBiomes.contains(holder)) continue;
                return true;
            }
        }
        return false;
    }

    private ChunkGeneratorStructureState(RandomState randomState, BiomeSource biomeSource, long levelSeed, long concentricRingsSeed, List<Holder<StructureSet>> possibleStructureSets, SpigotWorldConfig conf) {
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
        Set<Holder<Biome>> set = this.biomeSource.possibleBiomes();
        this.possibleStructureSets().forEach(structureSetHolder -> {
            StructurePlacement patt0$temp;
            StructureSet structureSet = (StructureSet)structureSetHolder.value();
            boolean flag = false;
            for (StructureSet.StructureSelectionEntry structureSelectionEntry : structureSet.structures()) {
                Structure structure = structureSelectionEntry.structure().value();
                if (!structure.biomes().stream().anyMatch(set::contains)) continue;
                this.placementsForStructure.computeIfAbsent(structure, key -> new ArrayList()).add(structureSet.placement());
                flag = true;
            }
            if (flag && (patt0$temp = structureSet.placement()) instanceof ConcentricRingsStructurePlacement) {
                ConcentricRingsStructurePlacement concentricRingsStructurePlacement = (ConcentricRingsStructurePlacement)patt0$temp;
                this.ringPositions.put(concentricRingsStructurePlacement, this.generateRingPositions((Holder<StructureSet>)structureSetHolder, concentricRingsStructurePlacement));
            }
        });
    }

    private CompletableFuture<List<ChunkPos>> generateRingPositions(Holder<StructureSet> structureSet, ConcentricRingsStructurePlacement placement) {
        RandomSource randomSource;
        if (placement.count() == 0) {
            return CompletableFuture.completedFuture(List.of());
        }
        Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
        int distance = placement.distance();
        int count = placement.count();
        ArrayList<CompletableFuture<ChunkPos>> list = new ArrayList<CompletableFuture<ChunkPos>>(count);
        int spread = placement.spread();
        HolderSet<Biome> holderSet = placement.preferredBiomes();
        RandomSource randomSource2 = randomSource = UniverseConfig.useSecureSeedLogic ? new WorldgenCryptoRandom(0, 0, Globals.Salt.STRONGHOLDS, 0L) : RandomSource.create();
        if (!UniverseConfig.useSecureSeedLogic) {
            if (this.conf.strongholdSeed != null && structureSet.is(BuiltinStructureSets.STRONGHOLDS)) {
                randomSource.setSeed(this.conf.strongholdSeed);
            } else {
                randomSource.setSeed(this.concentricRingsSeed);
            }
        }
        double d = randomSource.nextDouble() * Math.PI * 2.0;
        int i = 0;
        int i1 = 0;
        for (int i2 = 0; i2 < count; ++i2) {
            double d1 = (double)(4 * distance + distance * i1 * 6) + (randomSource.nextDouble() - 0.5) * ((double)distance * 2.5);
            int i3 = (int)Math.round(Math.cos(d) * d1);
            int i4 = (int)Math.round(Math.sin(d) * d1);
            RandomSource randomSource1 = randomSource.fork();
            list.add(CompletableFuture.supplyAsync(() -> {
                Pair<BlockPos, Holder<Biome>> pair = this.biomeSource.findBiomeHorizontal(SectionPos.sectionToBlockCoord(i3, 8), 0, SectionPos.sectionToBlockCoord(i4, 8), 112, holderSet::contains, randomSource1, this.randomState.sampler());
                if (pair != null) {
                    BlockPos blockPos = pair.getFirst();
                    return new ChunkPos(SectionPos.blockToSectionCoord(blockPos.getX()), SectionPos.blockToSectionCoord(blockPos.getZ()));
                }
                return new ChunkPos(i3, i4);
            }, Util.backgroundExecutor().forName("structureRings")));
            d += Math.PI * 2 / (double)spread;
            if (++i != spread) continue;
            i = 0;
            spread += 2 * spread / (++i1 + 1);
            spread = Math.min(spread, count - i2);
            d += randomSource.nextDouble() * Math.PI * 2.0;
        }
        return Util.sequence(list).thenApply(completed -> {
            double d2 = (double)stopwatch.stop().elapsed(TimeUnit.MILLISECONDS) / 1000.0;
            LOGGER.debug("Calculation for {} took {}s", (Object)structureSet, (Object)d2);
            return completed;
        });
    }

    public void ensureStructuresGenerated() {
        if (!this.hasGeneratedPositions) {
            this.generatePositions();
            this.hasGeneratedPositions = true;
        }
    }

    public @Nullable List<ChunkPos> getRingPositionsFor(ConcentricRingsStructurePlacement placement) {
        this.ensureStructuresGenerated();
        CompletableFuture<List<ChunkPos>> completableFuture = this.ringPositions.get(placement);
        return completableFuture != null ? completableFuture.join() : null;
    }

    public List<StructurePlacement> getPlacementsForStructure(Holder<Structure> structure) {
        this.ensureStructuresGenerated();
        return this.placementsForStructure.getOrDefault(structure.value(), List.of());
    }

    public RandomState randomState() {
        return this.randomState;
    }

    public boolean hasStructureChunkInRange(Holder<StructureSet> structureSet, int x, int z, int range) {
        StructurePlacement structurePlacement = structureSet.value().placement();
        for (int i = x - range; i <= x + range; ++i) {
            for (int i1 = z - range; i1 <= z + range; ++i1) {
                ResourceKey<StructureSet> resourceKey;
                if (structurePlacement instanceof KeyedRandomSpreadStructurePlacement) {
                    KeyedRandomSpreadStructurePlacement keyed = (KeyedRandomSpreadStructurePlacement)structurePlacement;
                    resourceKey = keyed.key;
                } else {
                    resourceKey = null;
                }
                if (!structurePlacement.isStructureChunk(this, i, i1, resourceKey)) continue;
                return true;
            }
        }
        return false;
    }

    public long getLevelSeed() {
        return this.levelSeed;
    }

    public static final class KeyedRandomSpreadStructurePlacement
    extends RandomSpreadStructurePlacement {
        public final ResourceKey<StructureSet> key;
        private static transient /* synthetic */ String ToSAqDXljj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public KeyedRandomSpreadStructurePlacement(ResourceKey<StructureSet> key, Vec3i locateOffset, StructurePlacement.FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt, Optional<StructurePlacement.ExclusionZone> exclusionZone, int spacing, int separation, RandomSpreadType spreadType) {
            super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, spacing, separation, spreadType);
            this.key = key;
        }
    }
}

