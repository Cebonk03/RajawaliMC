// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools;

import net.minecraft.core.Direction;
import java.util.Collection;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.util.SequencedPriorityIterator;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerLevel;
import org.apache.commons.lang3.mutable.MutableObject;
import net.minecraft.world.level.levelgen.RandomState;
import java.util.Iterator;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.core.RegistryAccess;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.AABB;
import com.google.common.collect.Lists;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.universeprojects.util.secureseed.WorldgenCryptoRandom;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.slf4j.Logger;

public class JigsawPlacement
{
    static final Logger LOGGER;
    private static final int UNSET_HEIGHT = Integer.MIN_VALUE;
    
    public static Optional<Structure.GenerationStub> addPieces(final Structure.GenerationContext context, final Holder<StructureTemplatePool> startPool, final Optional<Identifier> startJigsawName, final int maxDepth, final BlockPos pos, final boolean useExpansionHack, final Optional<Heightmap.Types> projectStartToHeightmap, final JigsawStructure.MaxDistance maxDistanceFromCenter, final PoolAliasLookup aliasLookup, final DimensionPadding dimensionPadding, final LiquidSettings liquidSettings) {
        final RegistryAccess registryAccess = context.registryAccess();
        final ChunkGenerator chunkGenerator = context.chunkGenerator();
        final StructureTemplateManager structureTemplateManager = context.structureTemplateManager();
        final LevelHeightAccessor levelHeightAccessor = context.heightAccessor();
        final WorldgenRandom worldgenRandom = UniverseConfig.useSecureSeedLogic ? new WorldgenCryptoRandom(context.chunkPos().x, context.chunkPos().z, Globals.Salt.JIGSAW_PLACEMENT, 0L) : context.random();
        final Registry<StructureTemplatePool> registry = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends StructureTemplatePool>>)Registries.TEMPLATE_POOL);
        final Rotation random = Rotation.getRandom(worldgenRandom);
        final StructureTemplatePool structureTemplatePool = startPool.unwrapKey().flatMap(key -> registry.getOptional(aliasLookup.lookup(key))).orElse(startPool.value());
        final StructurePoolElement randomTemplate = structureTemplatePool.getRandomTemplate(worldgenRandom);
        if (randomTemplate == EmptyPoolElement.INSTANCE) {
            return Optional.empty();
        }
        BlockPos blockPos;
        if (startJigsawName.isPresent()) {
            final Identifier identifier = startJigsawName.get();
            final Optional<BlockPos> randomNamedJigsaw = getRandomNamedJigsaw(randomTemplate, identifier, pos, random, structureTemplateManager, worldgenRandom);
            if (randomNamedJigsaw.isEmpty()) {
                JigsawPlacement.LOGGER.error("No starting jigsaw {} found in start pool {}", identifier, startPool.unwrapKey().map(resourceKey -> resourceKey.identifier().toString()).orElse("<unregistered>"));
                return Optional.empty();
            }
            blockPos = randomNamedJigsaw.get();
        }
        else {
            blockPos = pos;
        }
        final Vec3i vec3i = blockPos.subtract(pos);
        final BlockPos blockPos2 = pos.subtract(vec3i);
        final PoolElementStructurePiece poolElementStructurePiece = new PoolElementStructurePiece(structureTemplateManager, randomTemplate, blockPos2, randomTemplate.getGroundLevelDelta(), random, randomTemplate.getBoundingBox(structureTemplateManager, blockPos2, random), liquidSettings);
        final BoundingBox boundingBox = poolElementStructurePiece.getBoundingBox();
        final int i = (boundingBox.maxX() + boundingBox.minX()) / 2;
        final int i2 = (boundingBox.maxZ() + boundingBox.minZ()) / 2;
        final int i3 = projectStartToHeightmap.isEmpty() ? blockPos2.getY() : (pos.getY() + chunkGenerator.getFirstFreeHeight(i, i2, projectStartToHeightmap.get(), levelHeightAccessor, context.randomState()));
        final int i4 = boundingBox.minY() + poolElementStructurePiece.getGroundLevelDelta();
        poolElementStructurePiece.move(0, i3 - i4, 0);
        if (isStartTooCloseToWorldHeightLimits(levelHeightAccessor, dimensionPadding, poolElementStructurePiece.getBoundingBox())) {
            JigsawPlacement.LOGGER.debug("Center piece {} with bounding box {} does not fit dimension padding {}", randomTemplate, poolElementStructurePiece.getBoundingBox(), dimensionPadding);
            return Optional.empty();
        }
        final int i5 = i3 + vec3i.getY();
        return Optional.of(new Structure.GenerationStub(new BlockPos(i, i5, i2), builder -> {
            final List<PoolElementStructurePiece> list = (List<PoolElementStructurePiece>)Lists.newArrayList();
            list.add(poolElementStructurePiece);
            if (maxDepth > 0) {
                final AABB aabb = new AABB(i - maxDistanceFromCenter.horizontal(), Math.max(i4 - maxDistanceFromCenter.vertical(), levelHeightAccessor.getMinY() + dimensionPadding.bottom()), i1 - maxDistanceFromCenter.horizontal(), i + maxDistanceFromCenter.horizontal() + 1, Math.min(i4 + maxDistanceFromCenter.vertical() + 1, levelHeightAccessor.getMaxY() + 1 - dimensionPadding.top()), i1 + maxDistanceFromCenter.horizontal() + 1);
                final VoxelShape voxelShape = Shapes.join(Shapes.create(aabb), Shapes.create(AABB.of(boundingBox)), BooleanOp.ONLY_FIRST);
                addPieces(context.randomState(), maxDepth, useExpansionHack, chunkGenerator, structureTemplateManager, levelHeightAccessor, worldgenRandom, registry, poolElementStructurePiece, list, voxelShape, aliasLookup, liquidSettings);
                Objects.requireNonNull(builder);
                final Iterable<Object> iterable;
                iterable.forEach((Consumer<? super Object>)builder::addPiece);
            }
        }));
    }
    
    private static boolean isStartTooCloseToWorldHeightLimits(final LevelHeightAccessor level, final DimensionPadding padding, final BoundingBox boundingBox) {
        if (padding == DimensionPadding.ZERO) {
            return false;
        }
        final int i = level.getMinY() + padding.bottom();
        final int i2 = level.getMaxY() - padding.top();
        return boundingBox.minY() < i || boundingBox.maxY() > i2;
    }
    
    private static Optional<BlockPos> getRandomNamedJigsaw(final StructurePoolElement element, final Identifier startJigsawName, final BlockPos pos, final Rotation rotation, final StructureTemplateManager structureTemplateManager, final WorldgenRandom random) {
        for (final StructureTemplate.JigsawBlockInfo jigsawBlockInfo : element.getShuffledJigsawBlocks(structureTemplateManager, pos, rotation, random)) {
            if (startJigsawName.equals(jigsawBlockInfo.name())) {
                return Optional.of(jigsawBlockInfo.info().pos());
            }
        }
        return Optional.empty();
    }
    
    private static void addPieces(final RandomState randomState, final int maxDepth, final boolean useExpansionHack, final ChunkGenerator chunkGenerator, final StructureTemplateManager structureTemplateManager, final LevelHeightAccessor level, final RandomSource random, final Registry<StructureTemplatePool> pools, final PoolElementStructurePiece startPiece, final List<PoolElementStructurePiece> pieces, final VoxelShape free, final PoolAliasLookup aliasLookup, final LiquidSettings liquidSettings) {
        final Placer placer = new Placer(pools, maxDepth, chunkGenerator, structureTemplateManager, pieces, random);
        placer.tryPlacingChildren(startPiece, new MutableObject<VoxelShape>(free), 0, useExpansionHack, level, randomState, aliasLookup, liquidSettings);
        while (placer.placing.hasNext()) {
            final PieceState pieceState = placer.placing.next();
            placer.tryPlacingChildren(pieceState.piece, pieceState.free, pieceState.depth, useExpansionHack, level, randomState, aliasLookup, liquidSettings);
        }
    }
    
    public static boolean generateJigsaw(final ServerLevel level, final Holder<StructureTemplatePool> startPool, final Identifier startJigsawName, final int maxDepth, final BlockPos pos, final boolean keepJigsaws) {
        final ChunkGenerator generator = level.getChunkSource().getGenerator();
        final StructureTemplateManager structureManager = level.getStructureManager();
        final StructureManager structureManager2 = level.structureManager();
        final RandomSource random = level.getRandom();
        final Structure.GenerationContext generationContext = new Structure.GenerationContext(level.registryAccess(), generator, generator.getBiomeSource(), level.getChunkSource().randomState(), structureManager, level.getSeed(), new ChunkPos(pos), level, holder -> true);
        final Optional<Structure.GenerationStub> optional = addPieces(generationContext, startPool, Optional.of(startJigsawName), maxDepth, pos, false, Optional.empty(), new JigsawStructure.MaxDistance(128), PoolAliasLookup.EMPTY, JigsawStructure.DEFAULT_DIMENSION_PADDING, JigsawStructure.DEFAULT_LIQUID_SETTINGS);
        if (optional.isPresent()) {
            final StructurePiecesBuilder piecesBuilder = optional.get().getPiecesBuilder();
            for (final StructurePiece structurePiece : piecesBuilder.build().pieces()) {
                if (structurePiece instanceof final PoolElementStructurePiece poolElementStructurePiece) {
                    poolElementStructurePiece.place(level, structureManager2, generator, random, BoundingBox.infinite(), pos, keepJigsaws);
                }
            }
            return true;
        }
        return false;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record PieceState(PoolElementStructurePiece piece, MutableObject<VoxelShape> free, int depth) {}
    
    static final class Placer
    {
        private final Registry<StructureTemplatePool> pools;
        private final int maxDepth;
        private final ChunkGenerator chunkGenerator;
        private final StructureTemplateManager structureTemplateManager;
        private final List<? super PoolElementStructurePiece> pieces;
        private final RandomSource random;
        final SequencedPriorityIterator<PieceState> placing;
        
        Placer(final Registry<StructureTemplatePool> pools, final int maxDepth, final ChunkGenerator chunkGenerator, final StructureTemplateManager structureTemplateManager, final List<? super PoolElementStructurePiece> pieces, final RandomSource random) {
            this.placing = new SequencedPriorityIterator<PieceState>();
            this.pools = pools;
            this.maxDepth = maxDepth;
            this.chunkGenerator = chunkGenerator;
            this.structureTemplateManager = structureTemplateManager;
            this.pieces = pieces;
            this.random = random;
        }
        
        void tryPlacingChildren(final PoolElementStructurePiece piece, final MutableObject<VoxelShape> free, final int depth, final boolean useExpansionHack, final LevelHeightAccessor level, final RandomState random, final PoolAliasLookup poolAliasLookup, final LiquidSettings liquidSettings) {
            final StructurePoolElement element = piece.getElement();
            final BlockPos position = piece.getPosition();
            final Rotation rotation = piece.getRotation();
            final StructureTemplatePool.Projection projection = element.getProjection();
            final boolean flag = projection == StructureTemplatePool.Projection.RIGID;
            final MutableObject<VoxelShape> mutableObject = new MutableObject<VoxelShape>();
            final BoundingBox boundingBox = piece.getBoundingBox();
            final int minY = boundingBox.minY();
        Label_0086:
            while (true) {
                for (final StructureTemplate.JigsawBlockInfo jigsawBlockInfo : element.getShuffledJigsawBlocks(this.structureTemplateManager, position, rotation, this.random)) {
                    final StructureTemplate.StructureBlockInfo structureBlockInfo = jigsawBlockInfo.info();
                    final Direction frontFacing = JigsawBlock.getFrontFacing(structureBlockInfo.state());
                    final BlockPos blockPos = structureBlockInfo.pos();
                    final BlockPos blockPos2 = blockPos.relative(frontFacing);
                    final int i = blockPos.getY() - minY;
                    int i2 = Integer.MIN_VALUE;
                    final ResourceKey<StructureTemplatePool> resourceKey = poolAliasLookup.lookup(jigsawBlockInfo.pool());
                    final Optional<? extends Holder<StructureTemplatePool>> optional = this.pools.get(resourceKey);
                    if (optional.isEmpty()) {
                        JigsawPlacement.LOGGER.warn("Empty or non-existent pool: {}", resourceKey.identifier());
                    }
                    else {
                        final Holder<StructureTemplatePool> holder = (Holder<StructureTemplatePool>)optional.get();
                        if (holder.value().size() == 0 && !holder.is(Pools.EMPTY)) {
                            JigsawPlacement.LOGGER.warn("Empty or non-existent pool: {}", resourceKey.identifier());
                        }
                        else {
                            final Holder<StructureTemplatePool> fallback = holder.value().getFallback();
                            if (fallback.value().size() == 0 && !fallback.is(Pools.EMPTY)) {
                                JigsawPlacement.LOGGER.warn("Empty or non-existent fallback pool: {}", fallback.unwrapKey().map(key -> key.identifier().toString()).orElse("<unregistered>"));
                            }
                            else {
                                final boolean isInside = boundingBox.isInside(blockPos2);
                                MutableObject<VoxelShape> mutableObject2;
                                if (isInside) {
                                    mutableObject2 = mutableObject;
                                    if (mutableObject.get() == null) {
                                        mutableObject.setValue(Shapes.create(AABB.of(boundingBox)));
                                    }
                                }
                                else {
                                    mutableObject2 = free;
                                }
                                final List<StructurePoolElement> list = (List<StructurePoolElement>)Lists.newArrayList();
                                if (depth != this.maxDepth) {
                                    list.addAll(holder.value().getShuffledTemplates(this.random));
                                }
                                list.addAll(fallback.value().getShuffledTemplates(this.random));
                                final int placementPriority = jigsawBlockInfo.placementPriority();
                                for (final StructurePoolElement structurePoolElement : list) {
                                    if (structurePoolElement == EmptyPoolElement.INSTANCE) {
                                        break;
                                    }
                                    for (final Rotation rotation2 : Rotation.getShuffled(this.random)) {
                                        final List<StructureTemplate.JigsawBlockInfo> shuffledJigsawBlocks = structurePoolElement.getShuffledJigsawBlocks(this.structureTemplateManager, BlockPos.ZERO, rotation2, this.random);
                                        final BoundingBox boundingBox2 = structurePoolElement.getBoundingBox(this.structureTemplateManager, BlockPos.ZERO, rotation2);
                                        int i3;
                                        if (useExpansionHack && boundingBox2.getYSpan() <= 16) {
                                            i3 = shuffledJigsawBlocks.stream().mapToInt(info -> {
                                                final StructureTemplate.StructureBlockInfo structureBlockInfo2 = info.info();
                                                if (!boundingBox1.isInside(structureBlockInfo2.pos().relative(JigsawBlock.getFrontFacing(structureBlockInfo2.state())))) {
                                                    return 0;
                                                }
                                                else {
                                                    final ResourceKey<StructureTemplatePool> resourceKey2 = poolAliasLookup.lookup(info.pool());
                                                    final Optional<? extends Holder<StructureTemplatePool>> optional2 = this.pools.get(resourceKey2);
                                                    final Optional<Holder<StructureTemplatePool>> optional3 = optional2.map(holder1 -> holder1.value().getFallback());
                                                    final int i9 = optional2.map(holder1 -> holder1.value().getMaxSize(this.structureTemplateManager)).orElse(0);
                                                    final int i10 = optional3.map(holder1 -> holder1.value().getMaxSize(this.structureTemplateManager)).orElse(0);
                                                    return Math.max(i9, i10);
                                                }
                                            }).max().orElse(0);
                                        }
                                        else {
                                            i3 = 0;
                                        }
                                        for (final StructureTemplate.JigsawBlockInfo jigsawBlockInfo2 : shuffledJigsawBlocks) {
                                            if (JigsawBlock.canAttach(jigsawBlockInfo, jigsawBlockInfo2)) {
                                                final BlockPos blockPos3 = jigsawBlockInfo2.info().pos();
                                                final BlockPos blockPos4 = blockPos2.subtract(blockPos3);
                                                final BoundingBox boundingBox3 = structurePoolElement.getBoundingBox(this.structureTemplateManager, blockPos4, rotation2);
                                                final int minY2 = boundingBox3.minY();
                                                final StructureTemplatePool.Projection projection2 = structurePoolElement.getProjection();
                                                final boolean flag2 = projection2 == StructureTemplatePool.Projection.RIGID;
                                                final int y = blockPos3.getY();
                                                final int i4 = i - y + JigsawBlock.getFrontFacing(structureBlockInfo.state()).getStepY();
                                                int i5;
                                                if (flag && flag2) {
                                                    i5 = minY + i4;
                                                }
                                                else {
                                                    if (i2 == Integer.MIN_VALUE) {
                                                        i2 = this.chunkGenerator.getFirstFreeHeight(blockPos.getX(), blockPos.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level, random);
                                                    }
                                                    i5 = i2 - y;
                                                }
                                                final int i6 = i5 - minY2;
                                                final BoundingBox boundingBox4 = boundingBox3.moved(0, i6, 0);
                                                final BlockPos blockPos5 = blockPos4.offset(0, i6, 0);
                                                if (i3 > 0) {
                                                    final int max = Math.max(i3 + 1, boundingBox4.maxY() - boundingBox4.minY());
                                                    boundingBox4.encapsulate(new BlockPos(boundingBox4.minX(), boundingBox4.minY() + max, boundingBox4.minZ()));
                                                }
                                                if (Shapes.joinIsNotEmpty(mutableObject2.get(), Shapes.create(AABB.of(boundingBox4).deflate(0.25)), BooleanOp.ONLY_SECOND)) {
                                                    continue;
                                                }
                                                mutableObject2.setValue(Shapes.joinUnoptimized(mutableObject2.get(), Shapes.create(AABB.of(boundingBox4)), BooleanOp.ONLY_FIRST));
                                                final int max = piece.getGroundLevelDelta();
                                                int i7;
                                                if (flag2) {
                                                    i7 = max - i4;
                                                }
                                                else {
                                                    i7 = structurePoolElement.getGroundLevelDelta();
                                                }
                                                final PoolElementStructurePiece poolElementStructurePiece = new PoolElementStructurePiece(this.structureTemplateManager, structurePoolElement, blockPos5, i7, rotation2, boundingBox4, liquidSettings);
                                                int i8;
                                                if (flag) {
                                                    i8 = minY + i;
                                                }
                                                else if (flag2) {
                                                    i8 = i5 + y;
                                                }
                                                else {
                                                    if (i2 == Integer.MIN_VALUE) {
                                                        i2 = this.chunkGenerator.getFirstFreeHeight(blockPos.getX(), blockPos.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level, random);
                                                    }
                                                    i8 = i2 + i4 / 2;
                                                }
                                                piece.addJunction(new JigsawJunction(blockPos2.getX(), i8 - i + max, blockPos2.getZ(), i4, projection2));
                                                poolElementStructurePiece.addJunction(new JigsawJunction(blockPos.getX(), i8 - y + i7, blockPos.getZ(), -i4, projection));
                                                this.pieces.add(poolElementStructurePiece);
                                                if (depth + 1 <= this.maxDepth) {
                                                    final PieceState pieceState = new PieceState(poolElementStructurePiece, mutableObject2, depth + 1);
                                                    this.placing.add(pieceState, placementPriority);
                                                    continue Label_0086;
                                                }
                                                continue Label_0086;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                break;
            }
        }
    }
}
