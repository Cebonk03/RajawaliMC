// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.util.Util;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.util.Mth;
import java.util.Arrays;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import java.util.ArrayList;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import java.util.List;

public class Beardifier implements DensityFunctions.BeardifierOrMarker
{
    public static final int BEARD_KERNEL_RADIUS = 12;
    private static final int BEARD_KERNEL_SIZE = 24;
    private static final float[] BEARD_KERNEL;
    public static final Beardifier EMPTY;
    private final List<Rigid> pieces;
    private final List<JigsawJunction> junctions;
    private final BoundingBox affectedBox;
    
    public static Beardifier forStructuresInChunk(final StructureManager structureManager, final ChunkPos chunkPos) {
        final List<StructureStart> list = structureManager.startsForStructure(chunkPos, structure -> structure.terrainAdaptation() != TerrainAdjustment.NONE);
        if (list.isEmpty()) {
            return Beardifier.EMPTY;
        }
        final int minBlockX = chunkPos.getMinBlockX();
        final int minBlockZ = chunkPos.getMinBlockZ();
        final List<Rigid> list2 = new ArrayList<Rigid>();
        final List<JigsawJunction> list3 = new ArrayList<JigsawJunction>();
        BoundingBox boundingBox = null;
        for (final StructureStart structureStart : list) {
            final TerrainAdjustment terrainAdjustment = structureStart.getStructure().terrainAdaptation();
            for (final StructurePiece structurePiece : structureStart.getPieces()) {
                if (structurePiece.isCloseToChunk(chunkPos, 12)) {
                    if (structurePiece instanceof final PoolElementStructurePiece poolElementStructurePiece) {
                        final StructurePoolElement element = poolElementStructurePiece.getElement();
                        if (element instanceof final SinglePoolElement singlePoolElement) {
                            if (singlePoolElement.getProcessors().getRegisteredName().contains("fix_beards")) {
                                continue;
                            }
                        }
                        final StructureTemplatePool.Projection projection = poolElementStructurePiece.getElement().getProjection();
                        if (projection == StructureTemplatePool.Projection.RIGID) {
                            list2.add(new Rigid(poolElementStructurePiece.getBoundingBox(), terrainAdjustment, poolElementStructurePiece.getGroundLevelDelta()));
                            boundingBox = includeBoundingBox(boundingBox, structurePiece.getBoundingBox());
                        }
                        for (final JigsawJunction jigsawJunction : poolElementStructurePiece.getJunctions()) {
                            final int sourceX = jigsawJunction.getSourceX();
                            final int sourceZ = jigsawJunction.getSourceZ();
                            if (sourceX > minBlockX - 12 && sourceZ > minBlockZ - 12 && sourceX < minBlockX + 15 + 12 && sourceZ < minBlockZ + 15 + 12) {
                                list3.add(jigsawJunction);
                                final BoundingBox boundingBox2 = new BoundingBox(new BlockPos(sourceX, jigsawJunction.getSourceGroundY(), sourceZ));
                                boundingBox = includeBoundingBox(boundingBox, boundingBox2);
                            }
                        }
                    }
                    else {
                        list2.add(new Rigid(structurePiece.getBoundingBox(), terrainAdjustment, 0));
                        boundingBox = includeBoundingBox(boundingBox, structurePiece.getBoundingBox());
                    }
                }
            }
        }
        if (boundingBox == null) {
            return Beardifier.EMPTY;
        }
        final BoundingBox boundingBox3 = boundingBox.inflatedBy(24);
        return new Beardifier(List.copyOf((Collection<? extends Rigid>)list2), List.copyOf((Collection<? extends JigsawJunction>)list3), boundingBox3);
    }
    
    private static BoundingBox includeBoundingBox(final BoundingBox current, final BoundingBox toInclude) {
        return (current == null) ? toInclude : BoundingBox.encapsulating(current, toInclude);
    }
    
    @VisibleForTesting
    public Beardifier(final List<Rigid> pieces, final List<JigsawJunction> junctions, final BoundingBox affectedBox) {
        this.pieces = pieces;
        this.junctions = junctions;
        this.affectedBox = affectedBox;
    }
    
    @Override
    public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
        if (this.affectedBox == null) {
            Arrays.fill(array, 0.0);
        }
        else {
            super.fillArray(array, contextProvider);
        }
    }
    
    @Override
    public double compute(final DensityFunction.FunctionContext context) {
        if (this.affectedBox == null) {
            return 0.0;
        }
        final int i = context.blockX();
        final int i2 = context.blockY();
        final int i3 = context.blockZ();
        if (!this.affectedBox.isInside(i, i2, i3)) {
            return 0.0;
        }
        double d = 0.0;
        for (final Rigid rigid : this.pieces) {
            final BoundingBox boundingBox = rigid.box();
            final int groundLevelDelta = rigid.groundLevelDelta();
            final int max = Math.max(0, Math.max(boundingBox.minX() - i, i - boundingBox.maxX()));
            final int max2 = Math.max(0, Math.max(boundingBox.minZ() - i3, i3 - boundingBox.maxZ()));
            final int i4 = boundingBox.minY() + groundLevelDelta;
            final int i5 = i2 - i4;
            final int i6 = switch (rigid.terrainAdjustment()) {
                default -> throw new MatchException(null, null);
                case NONE -> 0;
                case BURY,  BEARD_THIN -> i5;
                case BEARD_BOX -> Math.max(0, Math.max(i4 - i2, i2 - boundingBox.maxY()));
                case ENCAPSULATE -> Math.max(0, Math.max(boundingBox.minY() - i2, i2 - boundingBox.maxY()));
            };
            final double n2 = d;
            d = n2 + switch (rigid.terrainAdjustment()) {
                default -> throw new MatchException(null, null);
                case NONE -> 0.0;
                case BURY -> getBuryContribution(max, i6 / 2.0, max2);
                case BEARD_THIN,  BEARD_BOX -> getBeardContribution(max, i6, max2, i5) * 0.8;
                case ENCAPSULATE -> getBuryContribution(max / 2.0, i6 / 2.0, max2 / 2.0) * 0.8;
            };
        }
        for (final JigsawJunction jigsawJunction : this.junctions) {
            final int i7 = i - jigsawJunction.getSourceX();
            final int groundLevelDelta = i2 - jigsawJunction.getSourceGroundY();
            final int max = i3 - jigsawJunction.getSourceZ();
            d += getBeardContribution(i7, groundLevelDelta, max, groundLevelDelta) * 0.4;
        }
        return d;
    }
    
    @Override
    public double minValue() {
        return Double.NEGATIVE_INFINITY;
    }
    
    @Override
    public double maxValue() {
        return Double.POSITIVE_INFINITY;
    }
    
    private static double getBuryContribution(final double x, final double y, final double z) {
        final double len = Mth.length(x, y, z);
        return Mth.clampedMap(len, 0.0, 6.0, 1.0, 0.0);
    }
    
    private static double getBeardContribution(final int x, final int y, final int z, final int height) {
        final int i = x + 12;
        final int i2 = y + 12;
        final int i3 = z + 12;
        if (isInKernelRange(i) && isInKernelRange(i2) && isInKernelRange(i3)) {
            final double d = height + 0.5;
            final double d2 = Mth.lengthSquared(x, d, z);
            final double d3 = -d * Mth.fastInvSqrt(d2 / 2.0) / 2.0;
            return d3 * Beardifier.BEARD_KERNEL[i3 * 24 * 24 + i * 24 + i2];
        }
        return 0.0;
    }
    
    private static boolean isInKernelRange(final int value) {
        return value >= 0 && value < 24;
    }
    
    private static double computeBeardContribution(final int x, final int y, final int z) {
        return computeBeardContribution(x, y + 0.5, z);
    }
    
    private static double computeBeardContribution(final int x, final double y, final int z) {
        final double d = Mth.lengthSquared(x, y, z);
        return Math.pow(2.718281828459045, -d / 16.0);
    }
    
    static {
        BEARD_KERNEL = Util.make(new float[13824], array -> {
            for (int i = 0; i < 24; ++i) {
                for (int i2 = 0; i2 < 24; ++i2) {
                    for (int i3 = 0; i3 < 24; ++i3) {
                        array[i * 24 * 24 + i2 * 24 + i3] = (float)computeBeardContribution(i2 - 12, i3 - 12, i - 12);
                    }
                }
            }
            return;
        });
        EMPTY = new Beardifier(List.of(), List.of(), null);
    }
    
    @VisibleForTesting
    record Rigid(BoundingBox box, TerrainAdjustment terrainAdjustment, int groundLevelDelta) {}
}
