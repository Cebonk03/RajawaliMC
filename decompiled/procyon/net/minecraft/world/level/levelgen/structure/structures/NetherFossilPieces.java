// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.resources.Identifier;

public class NetherFossilPieces
{
    private static final Identifier[] FOSSILS;
    
    public static void addPieces(final StructureTemplateManager structureManager, final StructurePieceAccessor pieces, final RandomSource random, final BlockPos pos) {
        final Rotation random2 = Rotation.getRandom(random);
        pieces.addPiece(new NetherFossilPiece(structureManager, Util.getRandom(NetherFossilPieces.FOSSILS, random), pos, random2));
    }
    
    static {
        FOSSILS = new Identifier[] { Identifier.withDefaultNamespace("nether_fossils/fossil_1"), Identifier.withDefaultNamespace("nether_fossils/fossil_2"), Identifier.withDefaultNamespace("nether_fossils/fossil_3"), Identifier.withDefaultNamespace("nether_fossils/fossil_4"), Identifier.withDefaultNamespace("nether_fossils/fossil_5"), Identifier.withDefaultNamespace("nether_fossils/fossil_6"), Identifier.withDefaultNamespace("nether_fossils/fossil_7"), Identifier.withDefaultNamespace("nether_fossils/fossil_8"), Identifier.withDefaultNamespace("nether_fossils/fossil_9"), Identifier.withDefaultNamespace("nether_fossils/fossil_10"), Identifier.withDefaultNamespace("nether_fossils/fossil_11"), Identifier.withDefaultNamespace("nether_fossils/fossil_12"), Identifier.withDefaultNamespace("nether_fossils/fossil_13"), Identifier.withDefaultNamespace("nether_fossils/fossil_14") };
    }
    
    public static class NetherFossilPiece extends TemplateStructurePiece
    {
        public NetherFossilPiece(final StructureTemplateManager structureManager, final Identifier location, final BlockPos pos, final Rotation rotation) {
            super(StructurePieceType.NETHER_FOSSIL, 0, structureManager, location, location.toString(), makeSettings(rotation), pos);
        }
        
        public NetherFossilPiece(final StructureTemplateManager structureManager, final CompoundTag tag) {
            super(StructurePieceType.NETHER_FOSSIL, tag, structureManager, identifier -> makeSettings(tag.read("Rot", Rotation.LEGACY_CODEC).orElseThrow()));
        }
        
        private static StructurePlaceSettings makeSettings(final Rotation rotation) {
            return new StructurePlaceSettings().setRotation(rotation).setMirror(Mirror.NONE).addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.store("Rot", Rotation.LEGACY_CODEC, super.placeSettings.getRotation());
        }
        
        @Override
        protected void handleDataMarker(final String name, final BlockPos pos, final ServerLevelAccessor level, final RandomSource random, final BoundingBox box) {
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            final BoundingBox boundingBox = super.template.getBoundingBox(super.placeSettings, super.templatePosition);
            box.encapsulate(boundingBox);
            super.postProcess(level, structureManager, generator, random, box, chunkPos, pos);
            this.placeDriedGhast(level, random, boundingBox, box);
        }
        
        private void placeDriedGhast(final WorldGenLevel level, final RandomSource random, final BoundingBox templateBox, final BoundingBox box) {
            final RandomSource randomSource = RandomSource.create(level.getSeed()).forkPositional().at(templateBox.getCenter());
            if (randomSource.nextFloat() < 0.5f) {
                final int i = templateBox.minX() + randomSource.nextInt(templateBox.getXSpan());
                final int minY = templateBox.minY();
                final int i2 = templateBox.minZ() + randomSource.nextInt(templateBox.getZSpan());
                final BlockPos blockPos = new BlockPos(i, minY, i2);
                if (level.getBlockState(blockPos).isAir() && box.isInside(blockPos)) {
                    level.setBlock(blockPos, Blocks.DRIED_GHAST.defaultBlockState().rotate(Rotation.getRandom(randomSource)), 2);
                }
            }
        }
    }
}
