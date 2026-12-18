// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.datafixers.util.Function8;
import com.mojang.serialization.Codec;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.level.NoiseColumn;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import java.util.Iterator;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.core.QuartPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.Structure;

public class RuinedPortalStructure extends Structure
{
    private static final String[] STRUCTURE_LOCATION_PORTALS;
    private static final String[] STRUCTURE_LOCATION_GIANT_PORTALS;
    private static final float PROBABILITY_OF_GIANT_PORTAL = 0.05f;
    private static final int MIN_Y_INDEX = 15;
    private final List<Setup> setups;
    public static final MapCodec<RuinedPortalStructure> CODEC;
    
    public RuinedPortalStructure(final StructureSettings settings, final List<Setup> setups) {
        super(settings);
        this.setups = setups;
    }
    
    public RuinedPortalStructure(final StructureSettings settings, final Setup setup) {
        this(settings, List.of(setup));
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        final RuinedPortalPiece.Properties properties = new RuinedPortalPiece.Properties();
        final WorldgenRandom worldgenRandom = context.random();
        Setup setup = null;
        Setup setup3 = null;
        if (this.setups.size() > 1) {
            float f = 0.0f;
            for (final Setup setup2 : this.setups) {
                f += setup2.weight();
            }
            float randomFloat = worldgenRandom.nextFloat();
            final Iterator<Setup> iterator2 = this.setups.iterator();
            while (iterator2.hasNext()) {
                setup3 = iterator2.next();
                randomFloat -= setup3.weight() / f;
                if (randomFloat < 0.0f) {
                    setup = setup3;
                    break;
                }
            }
        }
        else {
            setup = this.setups.get(0);
        }
        if (setup == null) {
            throw new IllegalStateException();
        }
        final Setup setup4 = setup;
        properties.airPocket = sample(worldgenRandom, setup4.airPocketProbability());
        properties.mossiness = setup4.mossiness();
        properties.overgrown = setup4.overgrown();
        properties.vines = setup4.vines();
        properties.replaceWithBlackstone = setup4.replaceWithBlackstone();
        Identifier identifier;
        if (worldgenRandom.nextFloat() < 0.05f) {
            identifier = Identifier.withDefaultNamespace(RuinedPortalStructure.STRUCTURE_LOCATION_GIANT_PORTALS[worldgenRandom.nextInt(RuinedPortalStructure.STRUCTURE_LOCATION_GIANT_PORTALS.length)]);
        }
        else {
            identifier = Identifier.withDefaultNamespace(RuinedPortalStructure.STRUCTURE_LOCATION_PORTALS[worldgenRandom.nextInt(RuinedPortalStructure.STRUCTURE_LOCATION_PORTALS.length)]);
        }
        final StructureTemplate structureTemplate = context.structureTemplateManager().getOrCreate(identifier);
        final Rotation rotation = Util.getRandom(Rotation.values(), worldgenRandom);
        final Mirror mirror = (worldgenRandom.nextFloat() < 0.5f) ? Mirror.NONE : Mirror.FRONT_BACK;
        final BlockPos blockPos = new BlockPos(structureTemplate.getSize().getX() / 2, 0, structureTemplate.getSize().getZ() / 2);
        final ChunkGenerator chunkGenerator = context.chunkGenerator();
        final LevelHeightAccessor levelHeightAccessor = context.heightAccessor();
        final RandomState randomState = context.randomState();
        final BlockPos worldPosition = context.chunkPos().getWorldPosition();
        final BoundingBox boundingBox = structureTemplate.getBoundingBox(worldPosition, rotation, blockPos, mirror);
        final BlockPos center = boundingBox.getCenter();
        final int i = chunkGenerator.getBaseHeight(center.getX(), center.getZ(), RuinedPortalPiece.getHeightMapType(setup4.placement()), levelHeightAccessor, randomState) - 1;
        final int i2 = findSuitableY(worldgenRandom, chunkGenerator, setup4.placement(), properties.airPocket, i, boundingBox.getYSpan(), boundingBox, levelHeightAccessor, randomState);
        final BlockPos blockPos2 = new BlockPos(worldPosition.getX(), i2, worldPosition.getZ());
        return Optional.of(new GenerationStub(blockPos2, structurePiecesBuilder -> {
            if (setup3.canBeCold()) {
                properties.cold = isCold(blockPos1, context.chunkGenerator().getBiomeSource().getNoiseBiome(QuartPos.fromBlock(blockPos1.getX()), QuartPos.fromBlock(blockPos1.getY()), QuartPos.fromBlock(blockPos1.getZ()), randomState.sampler()), chunkGenerator.getSeaLevel());
            }
            structurePiecesBuilder.addPiece(new RuinedPortalPiece(context.structureTemplateManager(), blockPos1, setup3.placement(), properties, identifier, structureTemplate, rotation, mirror, blockPos));
        }));
    }
    
    private static boolean sample(final WorldgenRandom random, final float threshold) {
        return threshold != 0.0f && (threshold == 1.0f || random.nextFloat() < threshold);
    }
    
    private static boolean isCold(final BlockPos pos, final Holder<Biome> biome, final int seaLevel) {
        return biome.value().coldEnoughToSnow(pos, seaLevel);
    }
    
    private static int findSuitableY(final RandomSource random, final ChunkGenerator chunkGenerator, final RuinedPortalPiece.VerticalPlacement verticalPlacement, final boolean airPocket, final int height, final int blockCountY, final BoundingBox box, final LevelHeightAccessor level, final RandomState randomState) {
        final int i = level.getMinY() + 15;
        int i2;
        if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.IN_NETHER) {
            if (airPocket) {
                i2 = Mth.randomBetweenInclusive(random, 32, 100);
            }
            else if (random.nextFloat() < 0.5f) {
                i2 = Mth.randomBetweenInclusive(random, 27, 29);
            }
            else {
                i2 = Mth.randomBetweenInclusive(random, 29, 100);
            }
        }
        else if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.IN_MOUNTAIN) {
            final int i3 = height - blockCountY;
            i2 = getRandomWithinInterval(random, 70, i3);
        }
        else if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.UNDERGROUND) {
            final int i3 = height - blockCountY;
            i2 = getRandomWithinInterval(random, i, i3);
        }
        else if (verticalPlacement == RuinedPortalPiece.VerticalPlacement.PARTLY_BURIED) {
            i2 = height - blockCountY + Mth.randomBetweenInclusive(random, 2, 8);
        }
        else {
            i2 = height;
        }
        final List<BlockPos> list = ImmutableList.of(new BlockPos(box.minX(), 0, box.minZ()), new BlockPos(box.maxX(), 0, box.minZ()), new BlockPos(box.minX(), 0, box.maxZ()), new BlockPos(box.maxX(), 0, box.maxZ()));
        final List<NoiseColumn> list2 = list.stream().map(pos -> chunkGenerator.getBaseColumn(pos.getX(), pos.getZ(), level, randomState)).collect((Collector<? super Object, ?, List<NoiseColumn>>)Collectors.toList());
        final Heightmap.Types types = (verticalPlacement == RuinedPortalPiece.VerticalPlacement.ON_OCEAN_FLOOR) ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;
        int i4;
        for (i4 = i2; i4 > i; --i4) {
            int i5 = 0;
            for (final NoiseColumn noiseColumn : list2) {
                final BlockState block = noiseColumn.getBlock(i4);
                if (types.isOpaque().test(block) && ++i5 == 3) {
                    return i4;
                }
            }
        }
        return i4;
    }
    
    private static int getRandomWithinInterval(final RandomSource random, final int min, final int max) {
        return (min < max) ? Mth.randomBetweenInclusive(random, min, max) : max;
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.RUINED_PORTAL;
    }
    
    static {
        STRUCTURE_LOCATION_PORTALS = new String[] { "ruined_portal/portal_1", "ruined_portal/portal_2", "ruined_portal/portal_3", "ruined_portal/portal_4", "ruined_portal/portal_5", "ruined_portal/portal_6", "ruined_portal/portal_7", "ruined_portal/portal_8", "ruined_portal/portal_9", "ruined_portal/portal_10" };
        STRUCTURE_LOCATION_GIANT_PORTALS = new String[] { "ruined_portal/giant_portal_1", "ruined_portal/giant_portal_2", "ruined_portal/giant_portal_3" };
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Structure.settingsCodec((RecordCodecBuilder.Instance<Structure>)instance), ExtraCodecs.nonEmptyList(Setup.CODEC.listOf()).fieldOf("setups").forGetter(structure -> structure.setups)).apply(instance, RuinedPortalStructure::new));
    }
    
    record Setup(RuinedPortalPiece.VerticalPlacement placement, float airPocketProbability, float mossiness, boolean overgrown, boolean vines, boolean canBeCold, boolean replaceWithBlackstone, float weight) {
        public static final Codec<Setup> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(RuinedPortalPiece.VerticalPlacement.CODEC.fieldOf("placement").forGetter(Setup::placement), Codec.floatRange(0.0f, 1.0f).fieldOf("air_pocket_probability").forGetter(Setup::airPocketProbability), Codec.floatRange(0.0f, 1.0f).fieldOf("mossiness").forGetter(Setup::mossiness), Codec.BOOL.fieldOf("overgrown").forGetter(Setup::overgrown), Codec.BOOL.fieldOf("vines").forGetter(Setup::vines), Codec.BOOL.fieldOf("can_be_cold").forGetter(Setup::canBeCold), Codec.BOOL.fieldOf("replace_with_blackstone").forGetter(Setup::replaceWithBlackstone), ExtraCodecs.POSITIVE_FLOAT.fieldOf("weight").forGetter(Setup::weight)).apply(instance, Setup::new));
        }
    }
}
