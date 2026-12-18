// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import java.util.function.BiFunction;
import net.minecraft.util.ExtraCodecs;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import com.mojang.serialization.DataResult;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasBinding;
import java.util.List;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.Structure;

public final class JigsawStructure extends Structure
{
    public static final DimensionPadding DEFAULT_DIMENSION_PADDING;
    public static final LiquidSettings DEFAULT_LIQUID_SETTINGS;
    public static final int MAX_TOTAL_STRUCTURE_RANGE = 128;
    public static final int MIN_DEPTH = 0;
    public static final int MAX_DEPTH = 20;
    public static final MapCodec<JigsawStructure> CODEC;
    private final Holder<StructureTemplatePool> startPool;
    private final Optional<Identifier> startJigsawName;
    private final int maxDepth;
    private final HeightProvider startHeight;
    private final boolean useExpansionHack;
    private final Optional<Heightmap.Types> projectStartToHeightmap;
    private final MaxDistance maxDistanceFromCenter;
    private final List<PoolAliasBinding> poolAliases;
    private final DimensionPadding dimensionPadding;
    private final LiquidSettings liquidSettings;
    
    private static DataResult<JigsawStructure> verifyRange(final JigsawStructure structure) {
        final int i = switch (structure.terrainAdaptation()) {
            default -> throw new MatchException(null, null);
            case NONE -> 0;
            case BURY,  BEARD_THIN,  BEARD_BOX,  ENCAPSULATE -> 12;
        };
        return (structure.maxDistanceFromCenter.horizontal() + i > 128) ? DataResult.error(() -> "Horizontal structure size including terrain adaptation must not exceed 128") : DataResult.success(structure);
    }
    
    public JigsawStructure(final StructureSettings settings, final Holder<StructureTemplatePool> startPool, final Optional<Identifier> startJigsawName, final int maxDepth, final HeightProvider startHeight, final boolean useExpansionHack, final Optional<Heightmap.Types> projectStartToHeightmap, final MaxDistance maxDistanceFromCenter, final List<PoolAliasBinding> poolAliases, final DimensionPadding dimensionPadding, final LiquidSettings liquidSettings) {
        super(settings);
        this.startPool = startPool;
        this.startJigsawName = startJigsawName;
        this.maxDepth = maxDepth;
        this.startHeight = startHeight;
        this.useExpansionHack = useExpansionHack;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.poolAliases = poolAliases;
        this.dimensionPadding = dimensionPadding;
        this.liquidSettings = liquidSettings;
    }
    
    public JigsawStructure(final StructureSettings settings, final Holder<StructureTemplatePool> startPool, final int maxDepth, final HeightProvider startHeight, final boolean useExpansionHack, final Heightmap.Types projectStartToHeightmap) {
        this(settings, startPool, Optional.empty(), maxDepth, startHeight, useExpansionHack, Optional.of(projectStartToHeightmap), new MaxDistance(80), List.of(), JigsawStructure.DEFAULT_DIMENSION_PADDING, JigsawStructure.DEFAULT_LIQUID_SETTINGS);
    }
    
    public JigsawStructure(final StructureSettings settings, final Holder<StructureTemplatePool> startPool, final int maxDepth, final HeightProvider startHeight, final boolean useExpansionHack) {
        this(settings, startPool, Optional.empty(), maxDepth, startHeight, useExpansionHack, Optional.empty(), new MaxDistance(80), List.of(), JigsawStructure.DEFAULT_DIMENSION_PADDING, JigsawStructure.DEFAULT_LIQUID_SETTINGS);
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        final ChunkPos chunkPos = context.chunkPos();
        final int i = this.startHeight.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
        final BlockPos blockPos = new BlockPos(chunkPos.getMinBlockX(), i, chunkPos.getMinBlockZ());
        return JigsawPlacement.addPieces(context, this.startPool, this.startJigsawName, this.maxDepth, blockPos, this.useExpansionHack, this.projectStartToHeightmap, this.maxDistanceFromCenter, PoolAliasLookup.create(this.poolAliases, blockPos, context.seed()), this.dimensionPadding, this.liquidSettings);
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.JIGSAW;
    }
    
    @VisibleForTesting
    public Holder<StructureTemplatePool> getStartPool() {
        return this.startPool;
    }
    
    @VisibleForTesting
    public List<PoolAliasBinding> getPoolAliases() {
        return this.poolAliases;
    }
    
    static {
        DEFAULT_DIMENSION_PADDING = DimensionPadding.ZERO;
        DEFAULT_LIQUID_SETTINGS = LiquidSettings.APPLY_WATERLOGGING;
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Structure.settingsCodec((RecordCodecBuilder.Instance<Structure>)instance), StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool), Identifier.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(structure -> structure.startJigsawName), Codec.intRange(0, 20).fieldOf("size").forGetter(structure -> structure.maxDepth), HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight), Codec.BOOL.fieldOf("use_expansion_hack").forGetter(structure -> structure.useExpansionHack), Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(structure -> structure.projectStartToHeightmap), MaxDistance.CODEC.fieldOf("max_distance_from_center").forGetter(structure -> structure.maxDistanceFromCenter), Codec.list(PoolAliasBinding.CODEC).optionalFieldOf("pool_aliases", List.of()).forGetter(structure -> structure.poolAliases), DimensionPadding.CODEC.optionalFieldOf("dimension_padding", JigsawStructure.DEFAULT_DIMENSION_PADDING).forGetter(structure -> structure.dimensionPadding), LiquidSettings.CODEC.optionalFieldOf("liquid_settings", JigsawStructure.DEFAULT_LIQUID_SETTINGS).forGetter(structure -> structure.liquidSettings)).apply(instance, JigsawStructure::new)).validate(JigsawStructure::verifyRange);
    }
    
    record MaxDistance(int horizontal, int vertical) {
        private static final Codec<Integer> HORIZONTAL_VALUE_CODEC;
        private static final Codec<MaxDistance> FULL_CODEC;
        public static final Codec<MaxDistance> CODEC;
        
        public MaxDistance(final int distance) {
            this(distance, distance);
        }
        
        static {
            HORIZONTAL_VALUE_CODEC = Codec.intRange(1, 128);
            FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(MaxDistance.HORIZONTAL_VALUE_CODEC.fieldOf("horizontal").forGetter(MaxDistance::horizontal), ExtraCodecs.intRange(1, 4064).optionalFieldOf("vertical", 4064).forGetter(MaxDistance::vertical)).apply(instance, MaxDistance::new));
            CODEC = Codec.either(MaxDistance.FULL_CODEC, MaxDistance.HORIZONTAL_VALUE_CODEC).xmap(either -> either.map(Function.identity(), MaxDistance::new), maxDistance -> (maxDistance.horizontal == maxDistance.vertical) ? Either.right(maxDistance.horizontal) : Either.left(maxDistance));
        }
    }
}
