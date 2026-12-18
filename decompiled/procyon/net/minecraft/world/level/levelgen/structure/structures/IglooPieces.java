// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.core.BlockPos;
import java.util.Map;
import net.minecraft.resources.Identifier;

public class IglooPieces
{
    public static final int GENERATION_HEIGHT = 90;
    static final Identifier STRUCTURE_LOCATION_IGLOO;
    private static final Identifier STRUCTURE_LOCATION_LADDER;
    private static final Identifier STRUCTURE_LOCATION_LABORATORY;
    static final Map<Identifier, BlockPos> PIVOTS;
    static final Map<Identifier, BlockPos> OFFSETS;
    
    public static void addPieces(final StructureTemplateManager structureTemplateManager, final BlockPos startPos, final Rotation rotation, final StructurePieceAccessor pieces, final RandomSource random) {
        if (random.nextDouble() < 0.5) {
            final int i = random.nextInt(8) + 4;
            pieces.addPiece(new IglooPiece(structureTemplateManager, IglooPieces.STRUCTURE_LOCATION_LABORATORY, startPos, rotation, i * 3));
            for (int i2 = 0; i2 < i - 1; ++i2) {
                pieces.addPiece(new IglooPiece(structureTemplateManager, IglooPieces.STRUCTURE_LOCATION_LADDER, startPos, rotation, i2 * 3));
            }
        }
        pieces.addPiece(new IglooPiece(structureTemplateManager, IglooPieces.STRUCTURE_LOCATION_IGLOO, startPos, rotation, 0));
    }
    
    static {
        STRUCTURE_LOCATION_IGLOO = Identifier.withDefaultNamespace("igloo/top");
        STRUCTURE_LOCATION_LADDER = Identifier.withDefaultNamespace("igloo/middle");
        STRUCTURE_LOCATION_LABORATORY = Identifier.withDefaultNamespace("igloo/bottom");
        PIVOTS = ImmutableMap.of(IglooPieces.STRUCTURE_LOCATION_IGLOO, new BlockPos(3, 5, 5), IglooPieces.STRUCTURE_LOCATION_LADDER, new BlockPos(1, 3, 1), IglooPieces.STRUCTURE_LOCATION_LABORATORY, new BlockPos(3, 6, 7));
        OFFSETS = ImmutableMap.of(IglooPieces.STRUCTURE_LOCATION_IGLOO, BlockPos.ZERO, IglooPieces.STRUCTURE_LOCATION_LADDER, new BlockPos(2, -3, 4), IglooPieces.STRUCTURE_LOCATION_LABORATORY, new BlockPos(0, -3, -2));
    }
    
    public static class IglooPiece extends TemplateStructurePiece
    {
        public IglooPiece(final StructureTemplateManager structureTemplateManager, final Identifier location, final BlockPos startPos, final Rotation rotation, final int down) {
            super(StructurePieceType.IGLOO, 0, structureTemplateManager, location, location.toString(), makeSettings(rotation, location), makePosition(location, startPos, down));
        }
        
        public IglooPiece(final StructureTemplateManager structureTemplateManager, final CompoundTag tag) {
            super(StructurePieceType.IGLOO, tag, structureTemplateManager, identifier -> makeSettings(tag.read("Rot", Rotation.LEGACY_CODEC).orElseThrow(), identifier));
        }
        
        private static StructurePlaceSettings makeSettings(final Rotation rotation, final Identifier location) {
            return new StructurePlaceSettings().setRotation(rotation).setMirror(Mirror.NONE).setRotationPivot(IglooPieces.PIVOTS.get(location)).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK).setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
        }
        
        private static BlockPos makePosition(final Identifier location, final BlockPos pos, final int down) {
            return pos.offset(IglooPieces.OFFSETS.get(location)).below(down);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.store("Rot", Rotation.LEGACY_CODEC, super.placeSettings.getRotation());
        }
        
        @Override
        protected void handleDataMarker(final String name, final BlockPos pos, final ServerLevelAccessor level, final RandomSource random, final BoundingBox box) {
            if ("chest".equals(name)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                this.setCraftLootTable(level, pos.below(), random, BuiltInLootTables.IGLOO_CHEST);
            }
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            final Identifier identifier = Identifier.parse(super.templateName);
            final StructurePlaceSettings structurePlaceSettings = makeSettings(super.placeSettings.getRotation(), identifier);
            final BlockPos blockPos = IglooPieces.OFFSETS.get(identifier);
            final BlockPos blockPos2 = super.templatePosition.offset(StructureTemplate.calculateRelativePosition(structurePlaceSettings, new BlockPos(3 - blockPos.getX(), 0, -blockPos.getZ())));
            final int height = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockPos2.getX(), blockPos2.getZ());
            final BlockPos blockPos3 = super.templatePosition;
            super.templatePosition = super.templatePosition.offset(0, height - 90 - 1, 0);
            super.postProcess(level, structureManager, generator, random, box, chunkPos, pos);
            if (identifier.equals(IglooPieces.STRUCTURE_LOCATION_IGLOO)) {
                final BlockPos blockPos4 = super.templatePosition.offset(StructureTemplate.calculateRelativePosition(structurePlaceSettings, new BlockPos(3, 0, 5)));
                final BlockState blockState = level.getBlockState(blockPos4.below());
                if (!blockState.isAir() && !blockState.is(Blocks.LADDER)) {
                    level.setBlock(blockPos4, Blocks.SNOW_BLOCK.defaultBlockState(), 3);
                }
            }
            super.templatePosition = blockPos3;
        }
    }
}
