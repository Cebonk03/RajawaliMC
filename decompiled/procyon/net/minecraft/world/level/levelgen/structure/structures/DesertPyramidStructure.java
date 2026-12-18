// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.CraftLootTable;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelReader;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.craftbukkit.block.CraftBrushableBlock;
import org.bukkit.craftbukkit.util.TransformerGeneratorAccess;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.world.level.block.Blocks;
import java.util.List;
import net.minecraft.util.Util;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import java.util.Collection;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.util.SortedArraySet;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.Structure;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.SinglePieceStructure;

public class DesertPyramidStructure extends SinglePieceStructure
{
    public static final MapCodec<DesertPyramidStructure> CODEC;
    
    public DesertPyramidStructure(final StructureSettings settings) {
        super(DesertPyramidPiece::new, 21, 21, settings);
    }
    
    @Override
    public void afterPlace(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator chunkGenerator, final RandomSource random, final BoundingBox boundingBox, final ChunkPos chunkPos, final PiecesContainer pieces) {
        final Set<BlockPos> set = (Set<BlockPos>)SortedArraySet.create(Vec3i::compareTo);
        for (final StructurePiece structurePiece : pieces.pieces()) {
            if (structurePiece instanceof final DesertPyramidPiece desertPyramidPiece) {
                set.addAll(desertPyramidPiece.getPotentialSuspiciousSandWorldPositions());
                placeSuspiciousSand(boundingBox, level, desertPyramidPiece.getRandomCollapsedRoofPos());
            }
        }
        final ObjectArrayList<BlockPos> list = new ObjectArrayList<BlockPos>((Collection<? extends BlockPos>)set.stream().toList());
        final RandomSource randomSource = RandomSource.create(level.getSeed()).forkPositional().at(pieces.calculateBoundingBox().getCenter());
        Util.shuffle(list, randomSource);
        int min = Math.min(set.size(), randomSource.nextInt(5, 8));
        for (final BlockPos blockPos : list) {
            if (min > 0) {
                --min;
                placeSuspiciousSand(boundingBox, level, blockPos);
            }
            else {
                if (!boundingBox.isInside(blockPos)) {
                    continue;
                }
                level.setBlock(blockPos, Blocks.SAND.defaultBlockState(), 2);
            }
        }
    }
    
    private static void placeSuspiciousSand(final BoundingBox boundingBox, final WorldGenLevel worldGenLevel, final BlockPos pos) {
        if (boundingBox.isInside(pos)) {
            if (worldGenLevel instanceof final TransformerGeneratorAccess transformerAccess) {
                if (transformerAccess.canTransformBlocks()) {
                    final CraftBrushableBlock brushableState = (CraftBrushableBlock)CraftBlockStates.getBlockState(worldGenLevel, pos, Blocks.SUSPICIOUS_SAND.defaultBlockState(), null);
                    brushableState.setLootTable(CraftLootTable.minecraftToBukkit(BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY));
                    brushableState.setSeed(pos.asLong());
                    transformerAccess.setCraftBlock(pos, brushableState, 2);
                    return;
                }
            }
            worldGenLevel.setBlock(pos, Blocks.SUSPICIOUS_SAND.defaultBlockState(), 2);
            worldGenLevel.getBlockEntity(pos, BlockEntityType.BRUSHABLE_BLOCK).ifPresent(brushableBlockEntity -> brushableBlockEntity.setLootTable(BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY, pos.asLong()));
        }
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.DESERT_PYRAMID;
    }
    
    static {
        CODEC = Structure.simpleCodec(DesertPyramidStructure::new);
    }
}
