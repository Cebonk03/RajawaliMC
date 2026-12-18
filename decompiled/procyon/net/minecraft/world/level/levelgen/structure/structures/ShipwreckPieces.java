// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import java.util.Iterator;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;

public class ShipwreckPieces
{
    private static final int NUMBER_OF_BLOCKS_ALLOWED_IN_WORLD_GEN_REGION = 32;
    static final BlockPos PIVOT;
    private static final Identifier[] STRUCTURE_LOCATION_BEACHED;
    private static final Identifier[] STRUCTURE_LOCATION_OCEAN;
    static final Map<String, ResourceKey<LootTable>> MARKERS_TO_LOOT;
    
    public static ShipwreckPiece addRandomPiece(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation, final StructurePieceAccessor pieces, final RandomSource random, final boolean isBeached) {
        final Identifier identifier = Util.getRandom(isBeached ? ShipwreckPieces.STRUCTURE_LOCATION_BEACHED : ShipwreckPieces.STRUCTURE_LOCATION_OCEAN, random);
        final ShipwreckPiece shipwreckPiece = new ShipwreckPiece(structureTemplateManager, identifier, pos, rotation, isBeached);
        pieces.addPiece(shipwreckPiece);
        return shipwreckPiece;
    }
    
    static {
        PIVOT = new BlockPos(4, 0, 15);
        STRUCTURE_LOCATION_BEACHED = new Identifier[] { Identifier.withDefaultNamespace("shipwreck/with_mast"), Identifier.withDefaultNamespace("shipwreck/sideways_full"), Identifier.withDefaultNamespace("shipwreck/sideways_fronthalf"), Identifier.withDefaultNamespace("shipwreck/sideways_backhalf"), Identifier.withDefaultNamespace("shipwreck/rightsideup_full"), Identifier.withDefaultNamespace("shipwreck/rightsideup_fronthalf"), Identifier.withDefaultNamespace("shipwreck/rightsideup_backhalf"), Identifier.withDefaultNamespace("shipwreck/with_mast_degraded"), Identifier.withDefaultNamespace("shipwreck/rightsideup_full_degraded"), Identifier.withDefaultNamespace("shipwreck/rightsideup_fronthalf_degraded"), Identifier.withDefaultNamespace("shipwreck/rightsideup_backhalf_degraded") };
        STRUCTURE_LOCATION_OCEAN = new Identifier[] { Identifier.withDefaultNamespace("shipwreck/with_mast"), Identifier.withDefaultNamespace("shipwreck/upsidedown_full"), Identifier.withDefaultNamespace("shipwreck/upsidedown_fronthalf"), Identifier.withDefaultNamespace("shipwreck/upsidedown_backhalf"), Identifier.withDefaultNamespace("shipwreck/sideways_full"), Identifier.withDefaultNamespace("shipwreck/sideways_fronthalf"), Identifier.withDefaultNamespace("shipwreck/sideways_backhalf"), Identifier.withDefaultNamespace("shipwreck/rightsideup_full"), Identifier.withDefaultNamespace("shipwreck/rightsideup_fronthalf"), Identifier.withDefaultNamespace("shipwreck/rightsideup_backhalf"), Identifier.withDefaultNamespace("shipwreck/with_mast_degraded"), Identifier.withDefaultNamespace("shipwreck/upsidedown_full_degraded"), Identifier.withDefaultNamespace("shipwreck/upsidedown_fronthalf_degraded"), Identifier.withDefaultNamespace("shipwreck/upsidedown_backhalf_degraded"), Identifier.withDefaultNamespace("shipwreck/sideways_full_degraded"), Identifier.withDefaultNamespace("shipwreck/sideways_fronthalf_degraded"), Identifier.withDefaultNamespace("shipwreck/sideways_backhalf_degraded"), Identifier.withDefaultNamespace("shipwreck/rightsideup_full_degraded"), Identifier.withDefaultNamespace("shipwreck/rightsideup_fronthalf_degraded"), Identifier.withDefaultNamespace("shipwreck/rightsideup_backhalf_degraded") };
        MARKERS_TO_LOOT = Map.of("map_chest", BuiltInLootTables.SHIPWRECK_MAP, "treasure_chest", BuiltInLootTables.SHIPWRECK_TREASURE, "supply_chest", BuiltInLootTables.SHIPWRECK_SUPPLY);
    }
    
    public static class ShipwreckPiece extends TemplateStructurePiece
    {
        private final boolean isBeached;
        
        public ShipwreckPiece(final StructureTemplateManager structureTemplateManager, final Identifier location, final BlockPos pos, final Rotation rotation, final boolean isBeached) {
            super(StructurePieceType.SHIPWRECK_PIECE, 0, structureTemplateManager, location, location.toString(), makeSettings(rotation), pos);
            this.isBeached = isBeached;
        }
        
        public ShipwreckPiece(final StructureTemplateManager structureTemplateManager, final CompoundTag tag) {
            super(StructurePieceType.SHIPWRECK_PIECE, tag, structureTemplateManager, identifier -> makeSettings(tag.read("Rot", Rotation.LEGACY_CODEC).orElseThrow()));
            this.isBeached = tag.getBooleanOr("isBeached", false);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("isBeached", this.isBeached);
            tag.store("Rot", Rotation.LEGACY_CODEC, super.placeSettings.getRotation());
        }
        
        private static StructurePlaceSettings makeSettings(final Rotation rotation) {
            return new StructurePlaceSettings().setRotation(rotation).setMirror(Mirror.NONE).setRotationPivot(ShipwreckPieces.PIVOT).addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        }
        
        @Override
        protected void handleDataMarker(final String name, final BlockPos pos, final ServerLevelAccessor level, final RandomSource random, final BoundingBox box) {
            final ResourceKey<LootTable> resourceKey = ShipwreckPieces.MARKERS_TO_LOOT.get(name);
            if (resourceKey != null) {
                this.setCraftLootTable(level, pos.below(), random, resourceKey);
            }
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            if (this.isTooBigToFitInWorldGenRegion()) {
                super.postProcess(level, structureManager, generator, random, box, chunkPos, pos);
            }
            else {
                int i = level.getMaxY() + 1;
                int i2 = 0;
                final Vec3i size = super.template.getSize();
                final Heightmap.Types types = this.isBeached ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG;
                final int i3 = size.getX() * size.getZ();
                if (i3 == 0) {
                    i2 = level.getHeight(types, super.templatePosition.getX(), super.templatePosition.getZ());
                }
                else {
                    final BlockPos blockPos = super.templatePosition.offset(size.getX() - 1, 0, size.getZ() - 1);
                    for (final BlockPos blockPos2 : BlockPos.betweenClosed(super.templatePosition, blockPos)) {
                        final int height = level.getHeight(types, blockPos2.getX(), blockPos2.getZ());
                        i2 += height;
                        i = Math.min(i, height);
                    }
                    i2 /= i3;
                }
                this.adjustPositionHeight(this.isBeached ? this.calculateBeachedPosition(i, random) : i2);
                super.postProcess(level, structureManager, generator, random, box, chunkPos, pos);
            }
        }
        
        public boolean isTooBigToFitInWorldGenRegion() {
            final Vec3i size = super.template.getSize();
            return size.getX() > 32 || size.getY() > 32;
        }
        
        public int calculateBeachedPosition(final int maxHeight, final RandomSource random) {
            return maxHeight - super.template.getSize().getY() / 2 - random.nextInt(3);
        }
        
        public void adjustPositionHeight(final int height) {
            super.templatePosition = new BlockPos(super.templatePosition.getX(), height, super.templatePosition.getZ());
        }
    }
}
