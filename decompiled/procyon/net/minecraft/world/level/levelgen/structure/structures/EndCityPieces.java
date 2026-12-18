// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import java.util.Iterator;
import java.util.Collection;
import com.google.common.collect.Lists;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.util.Tuple;
import java.util.List;

public class EndCityPieces
{
    private static final int MAX_GEN_DEPTH = 8;
    static final SectionGenerator HOUSE_TOWER_GENERATOR;
    static final List<Tuple<Rotation, BlockPos>> TOWER_BRIDGES;
    static final SectionGenerator TOWER_GENERATOR;
    static final SectionGenerator TOWER_BRIDGE_GENERATOR;
    static final List<Tuple<Rotation, BlockPos>> FAT_TOWER_BRIDGES;
    static final SectionGenerator FAT_TOWER_GENERATOR;
    
    static EndCityPiece addPiece(final StructureTemplateManager structureTemplateManager, final EndCityPiece piece, final BlockPos startPos, final String name, final Rotation rotation, final boolean overwrite) {
        final EndCityPiece endCityPiece = new EndCityPiece(structureTemplateManager, name, piece.templatePosition(), rotation, overwrite);
        final BlockPos blockPos = piece.template().calculateConnectedPosition(piece.placeSettings(), startPos, endCityPiece.placeSettings(), BlockPos.ZERO);
        endCityPiece.move(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        return endCityPiece;
    }
    
    public static void startHouseTower(final StructureTemplateManager structureTemplateManager, final BlockPos startPos, final Rotation rotation, final List<StructurePiece> pieces, final RandomSource random) {
        EndCityPieces.FAT_TOWER_GENERATOR.init();
        EndCityPieces.HOUSE_TOWER_GENERATOR.init();
        EndCityPieces.TOWER_BRIDGE_GENERATOR.init();
        EndCityPieces.TOWER_GENERATOR.init();
        EndCityPiece endCityPiece = addHelper(pieces, new EndCityPiece(structureTemplateManager, "base_floor", startPos, rotation, true));
        endCityPiece = addHelper(pieces, addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 0, -1), "second_floor_1", rotation, false));
        endCityPiece = addHelper(pieces, addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 4, -1), "third_floor_1", rotation, false));
        endCityPiece = addHelper(pieces, addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 8, -1), "third_roof", rotation, true));
        recursiveChildren(structureTemplateManager, EndCityPieces.TOWER_GENERATOR, 1, endCityPiece, null, pieces, random);
    }
    
    static EndCityPiece addHelper(final List<StructurePiece> pieces, final EndCityPiece piece) {
        pieces.add(piece);
        return piece;
    }
    
    static boolean recursiveChildren(final StructureTemplateManager structureTemplateManager, final SectionGenerator sectionGenerator, final int counter, final EndCityPiece piece, final BlockPos startPos, final List<StructurePiece> pieces, final RandomSource random) {
        if (counter > 8) {
            return false;
        }
        final List<StructurePiece> list = (List<StructurePiece>)Lists.newArrayList();
        if (sectionGenerator.generate(structureTemplateManager, counter, piece, startPos, list, random)) {
            boolean flag = false;
            final int randomInt = random.nextInt();
            for (final StructurePiece structurePiece : list) {
                structurePiece.setGenDepth(randomInt);
                final StructurePiece structurePiece2 = StructurePiece.findCollisionPiece(pieces, structurePiece.getBoundingBox());
                if (structurePiece2 != null && structurePiece2.getGenDepth() != piece.getGenDepth()) {
                    flag = true;
                    break;
                }
            }
            if (!flag) {
                pieces.addAll(list);
                return true;
            }
        }
        return false;
    }
    
    static {
        HOUSE_TOWER_GENERATOR = new SectionGenerator() {
            @Override
            public void init() {
            }
            
            @Override
            public boolean generate(final StructureTemplateManager structureTemplateManager, final int counter, final EndCityPiece piece, final BlockPos startPos, final List<StructurePiece> pieces, final RandomSource random) {
                if (counter > 8) {
                    return false;
                }
                final Rotation rotation = piece.placeSettings().getRotation();
                EndCityPiece endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, piece, startPos, "base_floor", rotation, true));
                final int randomInt = random.nextInt(3);
                if (randomInt == 0) {
                    endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 4, -1), "base_roof", rotation, true));
                }
                else if (randomInt == 1) {
                    endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 0, -1), "second_floor_2", rotation, false));
                    endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 8, -1), "second_roof", rotation, false));
                    EndCityPieces.recursiveChildren(structureTemplateManager, EndCityPieces.TOWER_GENERATOR, counter + 1, endCityPiece, null, pieces, random);
                }
                else if (randomInt == 2) {
                    endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 0, -1), "second_floor_2", rotation, false));
                    endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 4, -1), "third_floor_2", rotation, false));
                    endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 8, -1), "third_roof", rotation, true));
                    EndCityPieces.recursiveChildren(structureTemplateManager, EndCityPieces.TOWER_GENERATOR, counter + 1, endCityPiece, null, pieces, random);
                }
                return true;
            }
        };
        TOWER_BRIDGES = Lists.newArrayList(new Tuple((A)Rotation.NONE, (B)new BlockPos(1, -1, 0)), new Tuple((A)Rotation.CLOCKWISE_90, (B)new BlockPos(6, -1, 1)), new Tuple((A)Rotation.COUNTERCLOCKWISE_90, (B)new BlockPos(0, -1, 5)), new Tuple((A)Rotation.CLOCKWISE_180, (B)new BlockPos(5, -1, 6)));
        TOWER_GENERATOR = new SectionGenerator() {
            @Override
            public void init() {
            }
            
            @Override
            public boolean generate(final StructureTemplateManager structureTemplateManager, final int counter, final EndCityPiece piece, final BlockPos startPos, final List<StructurePiece> pieces, final RandomSource random) {
                final Rotation rotation = piece.placeSettings().getRotation();
                EndCityPiece endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, piece, new BlockPos(3 + random.nextInt(2), -3, 3 + random.nextInt(2)), "tower_base", rotation, true));
                endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(0, 7, 0), "tower_piece", rotation, true));
                EndCityPiece endCityPiece2 = (random.nextInt(3) == 0) ? endCityPiece : null;
                for (int i = 1 + random.nextInt(3), i2 = 0; i2 < i; ++i2) {
                    endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(0, 4, 0), "tower_piece", rotation, true));
                    if (i2 < i - 1 && random.nextBoolean()) {
                        endCityPiece2 = endCityPiece;
                    }
                }
                if (endCityPiece2 != null) {
                    for (final Tuple<Rotation, BlockPos> tuple : EndCityPieces.TOWER_BRIDGES) {
                        if (random.nextBoolean()) {
                            final EndCityPiece endCityPiece3 = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece2, tuple.getB(), "bridge_end", rotation.getRotated(tuple.getA()), true));
                            EndCityPieces.recursiveChildren(structureTemplateManager, EndCityPieces.TOWER_BRIDGE_GENERATOR, counter + 1, endCityPiece3, null, pieces, random);
                        }
                    }
                    endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 4, -1), "tower_top", rotation, true));
                }
                else {
                    if (counter != 7) {
                        return EndCityPieces.recursiveChildren(structureTemplateManager, EndCityPieces.FAT_TOWER_GENERATOR, counter + 1, endCityPiece, null, pieces, random);
                    }
                    endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(-1, 4, -1), "tower_top", rotation, true));
                }
                return true;
            }
        };
        TOWER_BRIDGE_GENERATOR = new SectionGenerator() {
            public boolean shipCreated;
            
            @Override
            public void init() {
                this.shipCreated = false;
            }
            
            @Override
            public boolean generate(final StructureTemplateManager structureTemplateManager, final int counter, final EndCityPiece piece, final BlockPos startPos, final List<StructurePiece> pieces, final RandomSource random) {
                final Rotation rotation = piece.placeSettings().getRotation();
                final int i = random.nextInt(4) + 1;
                EndCityPiece endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, piece, new BlockPos(0, 0, -4), "bridge_piece", rotation, true));
                endCityPiece.setGenDepth(-1);
                int i2 = 0;
                for (int i3 = 0; i3 < i; ++i3) {
                    if (random.nextBoolean()) {
                        endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(0, i2, -4), "bridge_piece", rotation, true));
                        i2 = 0;
                    }
                    else {
                        if (random.nextBoolean()) {
                            endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(0, i2, -4), "bridge_steep_stairs", rotation, true));
                        }
                        else {
                            endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(0, i2, -8), "bridge_gentle_stairs", rotation, true));
                        }
                        i2 = 4;
                    }
                }
                if (!this.shipCreated && random.nextInt(10 - counter) == 0) {
                    EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(-8 + random.nextInt(8), i2, -70 + random.nextInt(10)), "ship", rotation, true));
                    this.shipCreated = true;
                }
                else if (!EndCityPieces.recursiveChildren(structureTemplateManager, EndCityPieces.HOUSE_TOWER_GENERATOR, counter + 1, endCityPiece, new BlockPos(-3, i2 + 1, -11), pieces, random)) {
                    return false;
                }
                endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(4, i2, 0), "bridge_end", rotation.getRotated(Rotation.CLOCKWISE_180), true));
                endCityPiece.setGenDepth(-1);
                return true;
            }
        };
        FAT_TOWER_BRIDGES = Lists.newArrayList(new Tuple((A)Rotation.NONE, (B)new BlockPos(4, -1, 0)), new Tuple((A)Rotation.CLOCKWISE_90, (B)new BlockPos(12, -1, 4)), new Tuple((A)Rotation.COUNTERCLOCKWISE_90, (B)new BlockPos(0, -1, 8)), new Tuple((A)Rotation.CLOCKWISE_180, (B)new BlockPos(8, -1, 12)));
        FAT_TOWER_GENERATOR = new SectionGenerator() {
            @Override
            public void init() {
            }
            
            @Override
            public boolean generate(final StructureTemplateManager structureTemplateManager, final int counter, final EndCityPiece piece, final BlockPos startPos, final List<StructurePiece> pieces, final RandomSource random) {
                final Rotation rotation = piece.placeSettings().getRotation();
                EndCityPiece endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, piece, new BlockPos(-3, 4, -3), "fat_tower_base", rotation, true));
                endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(0, 4, 0), "fat_tower_middle", rotation, true));
                for (int i = 0; i < 2 && random.nextInt(3) != 0; ++i) {
                    endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(0, 8, 0), "fat_tower_middle", rotation, true));
                    for (final Tuple<Rotation, BlockPos> tuple : EndCityPieces.FAT_TOWER_BRIDGES) {
                        if (random.nextBoolean()) {
                            final EndCityPiece endCityPiece2 = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, tuple.getB(), "bridge_end", rotation.getRotated(tuple.getA()), true));
                            EndCityPieces.recursiveChildren(structureTemplateManager, EndCityPieces.TOWER_BRIDGE_GENERATOR, counter + 1, endCityPiece2, null, pieces, random);
                        }
                    }
                }
                endCityPiece = EndCityPieces.addHelper(pieces, EndCityPieces.addPiece(structureTemplateManager, endCityPiece, new BlockPos(-2, 8, -2), "fat_tower_top", rotation, true));
                return true;
            }
        };
    }
    
    public static class EndCityPiece extends TemplateStructurePiece
    {
        public EndCityPiece(final StructureTemplateManager structureTemplateManager, final String name, final BlockPos startPos, final Rotation rotation, final boolean overwrite) {
            super(StructurePieceType.END_CITY_PIECE, 0, structureTemplateManager, makeIdentifier(name), name, makeSettings(overwrite, rotation), startPos);
        }
        
        public EndCityPiece(final StructureTemplateManager structureTemplateManager, final CompoundTag tag) {
            super(StructurePieceType.END_CITY_PIECE, tag, structureTemplateManager, identifier -> makeSettings(tag.getBooleanOr("OW", false), tag.read("Rot", Rotation.LEGACY_CODEC).orElseThrow()));
        }
        
        private static StructurePlaceSettings makeSettings(final boolean overwrite, final Rotation rotation) {
            final BlockIgnoreProcessor blockIgnoreProcessor = overwrite ? BlockIgnoreProcessor.STRUCTURE_BLOCK : BlockIgnoreProcessor.STRUCTURE_AND_AIR;
            return new StructurePlaceSettings().setIgnoreEntities(true).addProcessor(blockIgnoreProcessor).setRotation(rotation);
        }
        
        @Override
        protected Identifier makeTemplateLocation() {
            return makeIdentifier(super.templateName);
        }
        
        private static Identifier makeIdentifier(final String templateName) {
            return Identifier.withDefaultNamespace("end_city/" + templateName);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.store("Rot", Rotation.LEGACY_CODEC, super.placeSettings.getRotation());
            tag.putBoolean("OW", super.placeSettings.getProcessors().get(0) == BlockIgnoreProcessor.STRUCTURE_BLOCK);
        }
        
        @Override
        protected void handleDataMarker(final String name, final BlockPos pos, final ServerLevelAccessor level, final RandomSource random, final BoundingBox box) {
            if (name.startsWith("Chest")) {
                final BlockPos blockPos = pos.below();
                if (box.isInside(blockPos)) {
                    this.setCraftLootTable(level, blockPos, random, BuiltInLootTables.END_CITY_TREASURE);
                }
            }
            else if (box.isInside(pos) && Level.isInSpawnableBounds(pos)) {
                if (name.startsWith("Sentry")) {
                    final Shulker shulker = EntityType.SHULKER.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                    if (shulker != null) {
                        shulker.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                        level.addFreshEntity(shulker);
                    }
                }
                else if (name.startsWith("Elytra")) {
                    final ItemFrame itemFrame = new ItemFrame(level.getLevel(), pos, super.placeSettings.getRotation().rotate(Direction.SOUTH));
                    itemFrame.setItem(new ItemStack(Items.ELYTRA), false);
                    level.addFreshEntity(itemFrame);
                }
            }
        }
    }
    
    interface SectionGenerator
    {
        void init();
        
        boolean generate(final StructureTemplateManager p0, final int p1, final EndCityPiece p2, final BlockPos p3, final List<StructurePiece> p4, final RandomSource p5);
    }
}
