// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import java.util.ArrayList;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.resources.Identifier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.block.Mirror;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.util.Util;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.Tuple;
import com.google.common.collect.Lists;
import java.util.Iterator;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import java.util.List;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class WoodlandMansionPieces
{
    public static void generateMansion(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation, final List<WoodlandMansionPiece> pieces, final RandomSource random) {
        final MansionGrid mansionGrid = new MansionGrid(random);
        final MansionPiecePlacer mansionPiecePlacer = new MansionPiecePlacer(structureTemplateManager, random);
        mansionPiecePlacer.createMansion(pos, rotation, pieces, mansionGrid);
    }
    
    static class FirstFloorRoomCollection extends FloorRoomCollection
    {
        @Override
        public String get1x1(final RandomSource random) {
            return "1x1_a" + (random.nextInt(5) + 1);
        }
        
        @Override
        public String get1x1Secret(final RandomSource random) {
            return "1x1_as" + (random.nextInt(4) + 1);
        }
        
        @Override
        public String get1x2SideEntrance(final RandomSource random, final boolean isStairs) {
            return "1x2_a" + (random.nextInt(9) + 1);
        }
        
        @Override
        public String get1x2FrontEntrance(final RandomSource random, final boolean isStairs) {
            return "1x2_b" + (random.nextInt(5) + 1);
        }
        
        @Override
        public String get1x2Secret(final RandomSource random) {
            return "1x2_s" + (random.nextInt(2) + 1);
        }
        
        @Override
        public String get2x2(final RandomSource random) {
            return "2x2_a" + (random.nextInt(4) + 1);
        }
        
        @Override
        public String get2x2Secret(final RandomSource random) {
            return "2x2_s1";
        }
    }
    
    abstract static class FloorRoomCollection
    {
        public abstract String get1x1(final RandomSource p0);
        
        public abstract String get1x1Secret(final RandomSource p0);
        
        public abstract String get1x2SideEntrance(final RandomSource p0, final boolean p1);
        
        public abstract String get1x2FrontEntrance(final RandomSource p0, final boolean p1);
        
        public abstract String get1x2Secret(final RandomSource p0);
        
        public abstract String get2x2(final RandomSource p0);
        
        public abstract String get2x2Secret(final RandomSource p0);
    }
    
    static class MansionGrid
    {
        private static final int DEFAULT_SIZE = 11;
        private static final int CLEAR = 0;
        private static final int CORRIDOR = 1;
        private static final int ROOM = 2;
        private static final int START_ROOM = 3;
        private static final int TEST_ROOM = 4;
        private static final int BLOCKED = 5;
        private static final int ROOM_1x1 = 65536;
        private static final int ROOM_1x2 = 131072;
        private static final int ROOM_2x2 = 262144;
        private static final int ROOM_ORIGIN_FLAG = 1048576;
        private static final int ROOM_DOOR_FLAG = 2097152;
        private static final int ROOM_STAIRS_FLAG = 4194304;
        private static final int ROOM_CORRIDOR_FLAG = 8388608;
        private static final int ROOM_TYPE_MASK = 983040;
        private static final int ROOM_ID_MASK = 65535;
        private final RandomSource random;
        final SimpleGrid baseGrid;
        final SimpleGrid thirdFloorGrid;
        final SimpleGrid[] floorRooms;
        final int entranceX;
        final int entranceY;
        
        public MansionGrid(final RandomSource random) {
            this.random = random;
            final int i = 11;
            this.entranceX = 7;
            this.entranceY = 4;
            (this.baseGrid = new SimpleGrid(11, 11, 5)).set(this.entranceX, this.entranceY, this.entranceX + 1, this.entranceY + 1, 3);
            this.baseGrid.set(this.entranceX - 1, this.entranceY, this.entranceX - 1, this.entranceY + 1, 2);
            this.baseGrid.set(this.entranceX + 2, this.entranceY - 2, this.entranceX + 3, this.entranceY + 3, 5);
            this.baseGrid.set(this.entranceX + 1, this.entranceY - 2, this.entranceX + 1, this.entranceY - 1, 1);
            this.baseGrid.set(this.entranceX + 1, this.entranceY + 2, this.entranceX + 1, this.entranceY + 3, 1);
            this.baseGrid.set(this.entranceX - 1, this.entranceY - 1, 1);
            this.baseGrid.set(this.entranceX - 1, this.entranceY + 2, 1);
            this.baseGrid.set(0, 0, 11, 1, 5);
            this.baseGrid.set(0, 9, 11, 11, 5);
            this.recursiveCorridor(this.baseGrid, this.entranceX, this.entranceY - 2, Direction.WEST, 6);
            this.recursiveCorridor(this.baseGrid, this.entranceX, this.entranceY + 3, Direction.WEST, 6);
            this.recursiveCorridor(this.baseGrid, this.entranceX - 2, this.entranceY - 1, Direction.WEST, 3);
            this.recursiveCorridor(this.baseGrid, this.entranceX - 2, this.entranceY + 2, Direction.WEST, 3);
            while (this.cleanEdges(this.baseGrid)) {}
            (this.floorRooms = new SimpleGrid[3])[0] = new SimpleGrid(11, 11, 5);
            this.floorRooms[1] = new SimpleGrid(11, 11, 5);
            this.floorRooms[2] = new SimpleGrid(11, 11, 5);
            this.identifyRooms(this.baseGrid, this.floorRooms[0]);
            this.identifyRooms(this.baseGrid, this.floorRooms[1]);
            this.floorRooms[0].set(this.entranceX + 1, this.entranceY, this.entranceX + 1, this.entranceY + 1, 8388608);
            this.floorRooms[1].set(this.entranceX + 1, this.entranceY, this.entranceX + 1, this.entranceY + 1, 8388608);
            this.thirdFloorGrid = new SimpleGrid(this.baseGrid.width, this.baseGrid.height, 5);
            this.setupThirdFloor();
            this.identifyRooms(this.thirdFloorGrid, this.floorRooms[2]);
        }
        
        public static boolean isHouse(final SimpleGrid layout, final int x, final int y) {
            final int i = layout.get(x, y);
            return i == 1 || i == 2 || i == 3 || i == 4;
        }
        
        public boolean isRoomId(final SimpleGrid layout, final int x, final int y, final int floor, final int roomId) {
            return (this.floorRooms[floor].get(x, y) & 0xFFFF) == roomId;
        }
        
        public Direction get1x2RoomDirection(final SimpleGrid layout, final int x, final int y, final int floor, final int roomId) {
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                if (this.isRoomId(layout, x + direction.getStepX(), y + direction.getStepZ(), floor, roomId)) {
                    return direction;
                }
            }
            return null;
        }
        
        private void recursiveCorridor(final SimpleGrid layout, final int x, final int y, final Direction direction, final int length) {
            if (length > 0) {
                layout.set(x, y, 1);
                layout.setif(x + direction.getStepX(), y + direction.getStepZ(), 0, 1);
                for (int i = 0; i < 8; ++i) {
                    final Direction direction2 = Direction.from2DDataValue(this.random.nextInt(4));
                    if (direction2 != direction.getOpposite() && (direction2 != Direction.EAST || !this.random.nextBoolean())) {
                        final int i2 = x + direction.getStepX();
                        final int i3 = y + direction.getStepZ();
                        if (layout.get(i2 + direction2.getStepX(), i3 + direction2.getStepZ()) == 0 && layout.get(i2 + direction2.getStepX() * 2, i3 + direction2.getStepZ() * 2) == 0) {
                            this.recursiveCorridor(layout, x + direction.getStepX() + direction2.getStepX(), y + direction.getStepZ() + direction2.getStepZ(), direction2, length - 1);
                            break;
                        }
                    }
                }
                final Direction clockWise = direction.getClockWise();
                final Direction direction2 = direction.getCounterClockWise();
                layout.setif(x + clockWise.getStepX(), y + clockWise.getStepZ(), 0, 2);
                layout.setif(x + direction2.getStepX(), y + direction2.getStepZ(), 0, 2);
                layout.setif(x + direction.getStepX() + clockWise.getStepX(), y + direction.getStepZ() + clockWise.getStepZ(), 0, 2);
                layout.setif(x + direction.getStepX() + direction2.getStepX(), y + direction.getStepZ() + direction2.getStepZ(), 0, 2);
                layout.setif(x + direction.getStepX() * 2, y + direction.getStepZ() * 2, 0, 2);
                layout.setif(x + clockWise.getStepX() * 2, y + clockWise.getStepZ() * 2, 0, 2);
                layout.setif(x + direction2.getStepX() * 2, y + direction2.getStepZ() * 2, 0, 2);
            }
        }
        
        private boolean cleanEdges(final SimpleGrid grid) {
            boolean flag = false;
            for (int i = 0; i < grid.height; ++i) {
                for (int i2 = 0; i2 < grid.width; ++i2) {
                    if (grid.get(i2, i) == 0) {
                        int i3 = 0;
                        i3 += (isHouse(grid, i2 + 1, i) ? 1 : 0);
                        i3 += (isHouse(grid, i2 - 1, i) ? 1 : 0);
                        i3 += (isHouse(grid, i2, i + 1) ? 1 : 0);
                        i3 += (isHouse(grid, i2, i - 1) ? 1 : 0);
                        if (i3 >= 3) {
                            grid.set(i2, i, 2);
                            flag = true;
                        }
                        else if (i3 == 2) {
                            int i4 = 0;
                            i4 += (isHouse(grid, i2 + 1, i + 1) ? 1 : 0);
                            i4 += (isHouse(grid, i2 - 1, i + 1) ? 1 : 0);
                            i4 += (isHouse(grid, i2 + 1, i - 1) ? 1 : 0);
                            i4 += (isHouse(grid, i2 - 1, i - 1) ? 1 : 0);
                            if (i4 <= 1) {
                                grid.set(i2, i, 2);
                                flag = true;
                            }
                        }
                    }
                }
            }
            return flag;
        }
        
        private void setupThirdFloor() {
            final List<Tuple<Integer, Integer>> list = (List<Tuple<Integer, Integer>>)Lists.newArrayList();
            final SimpleGrid simpleGrid = this.floorRooms[1];
            for (int i = 0; i < this.thirdFloorGrid.height; ++i) {
                for (int i2 = 0; i2 < this.thirdFloorGrid.width; ++i2) {
                    final int i3 = simpleGrid.get(i2, i);
                    final int i4 = i3 & 0xF0000;
                    if (i4 == 131072 && (i3 & 0x200000) == 0x200000) {
                        list.add(new Tuple<Integer, Integer>(i2, i));
                    }
                }
            }
            if (list.isEmpty()) {
                this.thirdFloorGrid.set(0, 0, this.thirdFloorGrid.width, this.thirdFloorGrid.height, 5);
            }
            else {
                final Tuple<Integer, Integer> tuple = list.get(this.random.nextInt(list.size()));
                final int i1x = simpleGrid.get(tuple.getA(), tuple.getB());
                simpleGrid.set(tuple.getA(), tuple.getB(), i1x | 0x400000);
                final Direction direction = this.get1x2RoomDirection(this.baseGrid, tuple.getA(), tuple.getB(), 1, i1x & 0xFFFF);
                final int i4 = tuple.getA() + direction.getStepX();
                final int i5 = tuple.getB() + direction.getStepZ();
                for (int i6 = 0; i6 < this.thirdFloorGrid.height; ++i6) {
                    for (int i7 = 0; i7 < this.thirdFloorGrid.width; ++i7) {
                        if (!isHouse(this.baseGrid, i7, i6)) {
                            this.thirdFloorGrid.set(i7, i6, 5);
                        }
                        else if (i7 == tuple.getA() && i6 == tuple.getB()) {
                            this.thirdFloorGrid.set(i7, i6, 3);
                        }
                        else if (i7 == i4 && i6 == i5) {
                            this.thirdFloorGrid.set(i7, i6, 3);
                            this.floorRooms[2].set(i7, i6, 8388608);
                        }
                    }
                }
                final List<Direction> list2 = (List<Direction>)Lists.newArrayList();
                for (final Direction direction2 : Direction.Plane.HORIZONTAL) {
                    if (this.thirdFloorGrid.get(i4 + direction2.getStepX(), i5 + direction2.getStepZ()) == 0) {
                        list2.add(direction2);
                    }
                }
                if (list2.isEmpty()) {
                    this.thirdFloorGrid.set(0, 0, this.thirdFloorGrid.width, this.thirdFloorGrid.height, 5);
                    simpleGrid.set(tuple.getA(), tuple.getB(), i1x);
                }
                else {
                    final Direction direction3 = list2.get(this.random.nextInt(list2.size()));
                    this.recursiveCorridor(this.thirdFloorGrid, i4 + direction3.getStepX(), i5 + direction3.getStepZ(), direction3, 4);
                    while (this.cleanEdges(this.thirdFloorGrid)) {}
                }
            }
        }
        
        private void identifyRooms(final SimpleGrid grid, final SimpleGrid floorRooms) {
            final ObjectArrayList<Tuple<Integer, Integer>> list = new ObjectArrayList<Tuple<Integer, Integer>>();
            for (int i = 0; i < grid.height; ++i) {
                for (int i2 = 0; i2 < grid.width; ++i2) {
                    if (grid.get(i2, i) == 2) {
                        list.add(new Tuple<Integer, Integer>(i2, i));
                    }
                }
            }
            Util.shuffle(list, this.random);
            int i = 10;
            for (final Tuple<Integer, Integer> tuple : list) {
                final int a = tuple.getA();
                final int b = tuple.getB();
                if (floorRooms.get(a, b) == 0) {
                    int i3 = a;
                    int i4 = a;
                    int i5 = b;
                    int i6 = b;
                    int i7 = 65536;
                    if (floorRooms.get(a + 1, b) == 0 && floorRooms.get(a, b + 1) == 0 && floorRooms.get(a + 1, b + 1) == 0 && grid.get(a + 1, b) == 2 && grid.get(a, b + 1) == 2 && grid.get(a + 1, b + 1) == 2) {
                        i4 = a + 1;
                        i6 = b + 1;
                        i7 = 262144;
                    }
                    else if (floorRooms.get(a - 1, b) == 0 && floorRooms.get(a, b + 1) == 0 && floorRooms.get(a - 1, b + 1) == 0 && grid.get(a - 1, b) == 2 && grid.get(a, b + 1) == 2 && grid.get(a - 1, b + 1) == 2) {
                        i3 = a - 1;
                        i6 = b + 1;
                        i7 = 262144;
                    }
                    else if (floorRooms.get(a - 1, b) == 0 && floorRooms.get(a, b - 1) == 0 && floorRooms.get(a - 1, b - 1) == 0 && grid.get(a - 1, b) == 2 && grid.get(a, b - 1) == 2 && grid.get(a - 1, b - 1) == 2) {
                        i3 = a - 1;
                        i5 = b - 1;
                        i7 = 262144;
                    }
                    else if (floorRooms.get(a + 1, b) == 0 && grid.get(a + 1, b) == 2) {
                        i4 = a + 1;
                        i7 = 131072;
                    }
                    else if (floorRooms.get(a, b + 1) == 0 && grid.get(a, b + 1) == 2) {
                        i6 = b + 1;
                        i7 = 131072;
                    }
                    else if (floorRooms.get(a - 1, b) == 0 && grid.get(a - 1, b) == 2) {
                        i3 = a - 1;
                        i7 = 131072;
                    }
                    else if (floorRooms.get(a, b - 1) == 0 && grid.get(a, b - 1) == 2) {
                        i5 = b - 1;
                        i7 = 131072;
                    }
                    int i8 = this.random.nextBoolean() ? i3 : i4;
                    int i9 = this.random.nextBoolean() ? i5 : i6;
                    int i10 = 2097152;
                    if (!grid.edgesTo(i8, i9, 1)) {
                        i8 = ((i8 == i3) ? i4 : i3);
                        i9 = ((i9 == i5) ? i6 : i5);
                        if (!grid.edgesTo(i8, i9, 1)) {
                            i9 = ((i9 == i5) ? i6 : i5);
                            if (!grid.edgesTo(i8, i9, 1)) {
                                i8 = ((i8 == i3) ? i4 : i3);
                                i9 = ((i9 == i5) ? i6 : i5);
                                if (!grid.edgesTo(i8, i9, 1)) {
                                    i10 = 0;
                                    i8 = i3;
                                    i9 = i5;
                                }
                            }
                        }
                    }
                    for (int i11 = i5; i11 <= i6; ++i11) {
                        for (int i12 = i3; i12 <= i4; ++i12) {
                            if (i12 == i8 && i11 == i9) {
                                floorRooms.set(i12, i11, 0x100000 | i10 | i7 | i);
                            }
                            else {
                                floorRooms.set(i12, i11, i7 | i);
                            }
                        }
                    }
                    ++i;
                }
            }
        }
    }
    
    static class MansionPiecePlacer
    {
        private final StructureTemplateManager structureTemplateManager;
        private final RandomSource random;
        private int startX;
        private int startY;
        
        public MansionPiecePlacer(final StructureTemplateManager structureTemplateManager, final RandomSource random) {
            this.structureTemplateManager = structureTemplateManager;
            this.random = random;
        }
        
        public void createMansion(final BlockPos pos, final Rotation rotation, final List<WoodlandMansionPiece> pieces, final MansionGrid grid) {
            final PlacementData placementData = new PlacementData();
            placementData.position = pos;
            placementData.rotation = rotation;
            placementData.wallType = "wall_flat";
            final PlacementData placementData2 = new PlacementData();
            this.entrance(pieces, placementData);
            placementData2.position = placementData.position.above(8);
            placementData2.rotation = placementData.rotation;
            placementData2.wallType = "wall_window";
            if (!pieces.isEmpty()) {}
            final SimpleGrid simpleGrid = grid.baseGrid;
            final SimpleGrid simpleGrid2 = grid.thirdFloorGrid;
            this.startX = grid.entranceX + 1;
            this.startY = grid.entranceY + 1;
            final int i = grid.entranceX + 1;
            final int i2 = grid.entranceY;
            this.traverseOuterWalls(pieces, placementData, simpleGrid, Direction.SOUTH, this.startX, this.startY, i, i2);
            this.traverseOuterWalls(pieces, placementData2, simpleGrid, Direction.SOUTH, this.startX, this.startY, i, i2);
            final PlacementData placementData3 = new PlacementData();
            placementData3.position = placementData.position.above(19);
            placementData3.rotation = placementData.rotation;
            placementData3.wallType = "wall_window";
            boolean flag = false;
            for (int i3 = 0; i3 < simpleGrid2.height && !flag; ++i3) {
                for (int i4 = simpleGrid2.width - 1; i4 >= 0 && !flag; --i4) {
                    if (MansionGrid.isHouse(simpleGrid2, i4, i3)) {
                        placementData3.position = placementData3.position.relative(rotation.rotate(Direction.SOUTH), 8 + (i3 - this.startY) * 8);
                        placementData3.position = placementData3.position.relative(rotation.rotate(Direction.EAST), (i4 - this.startX) * 8);
                        this.traverseWallPiece(pieces, placementData3);
                        this.traverseOuterWalls(pieces, placementData3, simpleGrid2, Direction.SOUTH, i4, i3, i4, i3);
                        flag = true;
                    }
                }
            }
            this.createRoof(pieces, pos.above(16), rotation, simpleGrid, simpleGrid2);
            this.createRoof(pieces, pos.above(27), rotation, simpleGrid2, null);
            if (!pieces.isEmpty()) {}
            final FloorRoomCollection[] floorRoomCollections = { new FirstFloorRoomCollection(), new SecondFloorRoomCollection(), new ThirdFloorRoomCollection() };
            for (int i3x = 0; i3x < 3; ++i3x) {
                final BlockPos blockPos = pos.above(8 * i3x + ((i3x == 2) ? 3 : 0));
                final SimpleGrid simpleGrid3 = grid.floorRooms[i3x];
                final SimpleGrid simpleGrid4 = (i3x == 2) ? simpleGrid2 : simpleGrid;
                final String string = (i3x == 0) ? "carpet_south_1" : "carpet_south_2";
                final String string2 = (i3x == 0) ? "carpet_west_1" : "carpet_west_2";
                for (int i5 = 0; i5 < simpleGrid4.height; ++i5) {
                    for (int i6 = 0; i6 < simpleGrid4.width; ++i6) {
                        if (simpleGrid4.get(i6, i5) == 1) {
                            BlockPos blockPos2 = blockPos.relative(rotation.rotate(Direction.SOUTH), 8 + (i5 - this.startY) * 8);
                            blockPos2 = blockPos2.relative(rotation.rotate(Direction.EAST), (i6 - this.startX) * 8);
                            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "corridor_floor", blockPos2, rotation));
                            if (simpleGrid4.get(i6, i5 - 1) == 1 || (simpleGrid3.get(i6, i5 - 1) & 0x800000) == 0x800000) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "carpet_north", blockPos2.relative(rotation.rotate(Direction.EAST), 1).above(), rotation));
                            }
                            if (simpleGrid4.get(i6 + 1, i5) == 1 || (simpleGrid3.get(i6 + 1, i5) & 0x800000) == 0x800000) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "carpet_east", blockPos2.relative(rotation.rotate(Direction.SOUTH), 1).relative(rotation.rotate(Direction.EAST), 5).above(), rotation));
                            }
                            if (simpleGrid4.get(i6, i5 + 1) == 1 || (simpleGrid3.get(i6, i5 + 1) & 0x800000) == 0x800000) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, string, blockPos2.relative(rotation.rotate(Direction.SOUTH), 5).relative(rotation.rotate(Direction.WEST), 1), rotation));
                            }
                            if (simpleGrid4.get(i6 - 1, i5) == 1 || (simpleGrid3.get(i6 - 1, i5) & 0x800000) == 0x800000) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, string2, blockPos2.relative(rotation.rotate(Direction.WEST), 1).relative(rotation.rotate(Direction.NORTH), 1), rotation));
                            }
                        }
                    }
                }
                final String string3 = (i3x == 0) ? "indoors_wall_1" : "indoors_wall_2";
                final String string4 = (i3x == 0) ? "indoors_door_1" : "indoors_door_2";
                final List<Direction> list = (List<Direction>)Lists.newArrayList();
                for (int i7 = 0; i7 < simpleGrid4.height; ++i7) {
                    for (int i8 = 0; i8 < simpleGrid4.width; ++i8) {
                        boolean flag2 = i3x == 2 && simpleGrid4.get(i8, i7) == 3;
                        if (simpleGrid4.get(i8, i7) == 2 || flag2) {
                            final int i9 = simpleGrid3.get(i8, i7);
                            final int i10 = i9 & 0xF0000;
                            final int i11 = i9 & 0xFFFF;
                            flag2 = (flag2 && (i9 & 0x800000) == 0x800000);
                            list.clear();
                            if ((i9 & 0x200000) == 0x200000) {
                                for (final Direction direction : Direction.Plane.HORIZONTAL) {
                                    if (simpleGrid4.get(i8 + direction.getStepX(), i7 + direction.getStepZ()) == 1) {
                                        list.add(direction);
                                    }
                                }
                            }
                            Direction direction2 = null;
                            if (!list.isEmpty()) {
                                direction2 = list.get(this.random.nextInt(list.size()));
                            }
                            else if ((i9 & 0x100000) == 0x100000) {
                                direction2 = Direction.UP;
                            }
                            BlockPos blockPos3 = blockPos.relative(rotation.rotate(Direction.SOUTH), 8 + (i7 - this.startY) * 8);
                            blockPos3 = blockPos3.relative(rotation.rotate(Direction.EAST), -1 + (i8 - this.startX) * 8);
                            if (MansionGrid.isHouse(simpleGrid4, i8 - 1, i7) && !grid.isRoomId(simpleGrid4, i8 - 1, i7, i3x, i11)) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, (direction2 == Direction.WEST) ? string4 : string3, blockPos3, rotation));
                            }
                            if (simpleGrid4.get(i8 + 1, i7) == 1 && !flag2) {
                                final BlockPos blockPos4 = blockPos3.relative(rotation.rotate(Direction.EAST), 8);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, (direction2 == Direction.EAST) ? string4 : string3, blockPos4, rotation));
                            }
                            if (MansionGrid.isHouse(simpleGrid4, i8, i7 + 1) && !grid.isRoomId(simpleGrid4, i8, i7 + 1, i3x, i11)) {
                                BlockPos blockPos4 = blockPos3.relative(rotation.rotate(Direction.SOUTH), 7);
                                blockPos4 = blockPos4.relative(rotation.rotate(Direction.EAST), 7);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, (direction2 == Direction.SOUTH) ? string4 : string3, blockPos4, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }
                            if (simpleGrid4.get(i8, i7 - 1) == 1 && !flag2) {
                                BlockPos blockPos4 = blockPos3.relative(rotation.rotate(Direction.NORTH), 1);
                                blockPos4 = blockPos4.relative(rotation.rotate(Direction.EAST), 7);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, (direction2 == Direction.NORTH) ? string4 : string3, blockPos4, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }
                            if (i10 == 65536) {
                                this.addRoom1x1(pieces, blockPos3, rotation, direction2, floorRoomCollections[i3x]);
                            }
                            else if (i10 == 131072 && direction2 != null) {
                                final Direction direction3 = grid.get1x2RoomDirection(simpleGrid4, i8, i7, i3x, i11);
                                final boolean flag3 = (i9 & 0x400000) == 0x400000;
                                this.addRoom1x2(pieces, blockPos3, rotation, direction3, direction2, floorRoomCollections[i3x], flag3);
                            }
                            else if (i10 == 262144 && direction2 != null && direction2 != Direction.UP) {
                                Direction direction3 = direction2.getClockWise();
                                if (!grid.isRoomId(simpleGrid4, i8 + direction3.getStepX(), i7 + direction3.getStepZ(), i3x, i11)) {
                                    direction3 = direction3.getOpposite();
                                }
                                this.addRoom2x2(pieces, blockPos3, rotation, direction3, direction2, floorRoomCollections[i3x]);
                            }
                            else if (i10 == 262144 && direction2 == Direction.UP) {
                                this.addRoom2x2Secret(pieces, blockPos3, rotation, floorRoomCollections[i3x]);
                            }
                        }
                    }
                }
            }
        }
        
        private void traverseOuterWalls(final List<WoodlandMansionPiece> pieces, final PlacementData data, final SimpleGrid layout, Direction direction, final int startX, final int startY, final int entranceX, final int entranceY) {
            int i = startX;
            int i2 = startY;
            final Direction direction2 = direction;
            do {
                if (!MansionGrid.isHouse(layout, i + direction.getStepX(), i2 + direction.getStepZ())) {
                    this.traverseTurn(pieces, data);
                    direction = direction.getClockWise();
                    if (i == entranceX && i2 == entranceY && direction2 == direction) {
                        continue;
                    }
                    this.traverseWallPiece(pieces, data);
                }
                else if (MansionGrid.isHouse(layout, i + direction.getStepX(), i2 + direction.getStepZ()) && MansionGrid.isHouse(layout, i + direction.getStepX() + direction.getCounterClockWise().getStepX(), i2 + direction.getStepZ() + direction.getCounterClockWise().getStepZ())) {
                    this.traverseInnerTurn(pieces, data);
                    i += direction.getStepX();
                    i2 += direction.getStepZ();
                    direction = direction.getCounterClockWise();
                }
                else {
                    i += direction.getStepX();
                    i2 += direction.getStepZ();
                    if (i == entranceX && i2 == entranceY && direction2 == direction) {
                        continue;
                    }
                    this.traverseWallPiece(pieces, data);
                }
            } while (i != entranceX || i2 != entranceY || direction2 != direction);
        }
        
        private void createRoof(final List<WoodlandMansionPiece> pieces, final BlockPos pos, final Rotation rotation, final SimpleGrid layout, final SimpleGrid nextFloorLayout) {
            for (int i = 0; i < layout.height; ++i) {
                for (int i2 = 0; i2 < layout.width; ++i2) {
                    BlockPos blockPos = pos.relative(rotation.rotate(Direction.SOUTH), 8 + (i - this.startY) * 8);
                    blockPos = blockPos.relative(rotation.rotate(Direction.EAST), (i2 - this.startX) * 8);
                    final boolean flag = nextFloorLayout != null && MansionGrid.isHouse(nextFloorLayout, i2, i);
                    if (MansionGrid.isHouse(layout, i2, i) && !flag) {
                        pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof", blockPos.above(3), rotation));
                        if (!MansionGrid.isHouse(layout, i2 + 1, i)) {
                            final BlockPos blockPos2 = blockPos.relative(rotation.rotate(Direction.EAST), 6);
                            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", blockPos2, rotation));
                        }
                        if (!MansionGrid.isHouse(layout, i2 - 1, i)) {
                            BlockPos blockPos2 = blockPos.relative(rotation.rotate(Direction.EAST), 0);
                            blockPos2 = blockPos2.relative(rotation.rotate(Direction.SOUTH), 7);
                            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", blockPos2, rotation.getRotated(Rotation.CLOCKWISE_180)));
                        }
                        if (!MansionGrid.isHouse(layout, i2, i - 1)) {
                            final BlockPos blockPos2 = blockPos.relative(rotation.rotate(Direction.WEST), 1);
                            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", blockPos2, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                        }
                        if (!MansionGrid.isHouse(layout, i2, i + 1)) {
                            BlockPos blockPos2 = blockPos.relative(rotation.rotate(Direction.EAST), 6);
                            blockPos2 = blockPos2.relative(rotation.rotate(Direction.SOUTH), 6);
                            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", blockPos2, rotation.getRotated(Rotation.CLOCKWISE_90)));
                        }
                    }
                }
            }
            if (nextFloorLayout != null) {
                for (int i = 0; i < layout.height; ++i) {
                    for (int i1x = 0; i1x < layout.width; ++i1x) {
                        BlockPos var17 = pos.relative(rotation.rotate(Direction.SOUTH), 8 + (i - this.startY) * 8);
                        var17 = var17.relative(rotation.rotate(Direction.EAST), (i1x - this.startX) * 8);
                        final boolean flag = MansionGrid.isHouse(nextFloorLayout, i1x, i);
                        if (MansionGrid.isHouse(layout, i1x, i) && flag) {
                            if (!MansionGrid.isHouse(layout, i1x + 1, i)) {
                                final BlockPos blockPos2 = var17.relative(rotation.rotate(Direction.EAST), 7);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", blockPos2, rotation));
                            }
                            if (!MansionGrid.isHouse(layout, i1x - 1, i)) {
                                BlockPos blockPos2 = var17.relative(rotation.rotate(Direction.WEST), 1);
                                blockPos2 = blockPos2.relative(rotation.rotate(Direction.SOUTH), 6);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", blockPos2, rotation.getRotated(Rotation.CLOCKWISE_180)));
                            }
                            if (!MansionGrid.isHouse(layout, i1x, i - 1)) {
                                BlockPos blockPos2 = var17.relative(rotation.rotate(Direction.WEST), 0);
                                blockPos2 = blockPos2.relative(rotation.rotate(Direction.NORTH), 1);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", blockPos2, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                            }
                            if (!MansionGrid.isHouse(layout, i1x, i + 1)) {
                                BlockPos blockPos2 = var17.relative(rotation.rotate(Direction.EAST), 6);
                                blockPos2 = blockPos2.relative(rotation.rotate(Direction.SOUTH), 7);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", blockPos2, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }
                            if (!MansionGrid.isHouse(layout, i1x + 1, i)) {
                                if (!MansionGrid.isHouse(layout, i1x, i - 1)) {
                                    BlockPos blockPos2 = var17.relative(rotation.rotate(Direction.EAST), 7);
                                    blockPos2 = blockPos2.relative(rotation.rotate(Direction.NORTH), 2);
                                    pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", blockPos2, rotation));
                                }
                                if (!MansionGrid.isHouse(layout, i1x, i + 1)) {
                                    BlockPos blockPos2 = var17.relative(rotation.rotate(Direction.EAST), 8);
                                    blockPos2 = blockPos2.relative(rotation.rotate(Direction.SOUTH), 7);
                                    pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", blockPos2, rotation.getRotated(Rotation.CLOCKWISE_90)));
                                }
                            }
                            if (!MansionGrid.isHouse(layout, i1x - 1, i)) {
                                if (!MansionGrid.isHouse(layout, i1x, i - 1)) {
                                    BlockPos blockPos2 = var17.relative(rotation.rotate(Direction.WEST), 2);
                                    blockPos2 = blockPos2.relative(rotation.rotate(Direction.NORTH), 1);
                                    pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", blockPos2, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                                }
                                if (!MansionGrid.isHouse(layout, i1x, i + 1)) {
                                    BlockPos blockPos2 = var17.relative(rotation.rotate(Direction.WEST), 1);
                                    blockPos2 = blockPos2.relative(rotation.rotate(Direction.SOUTH), 8);
                                    pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", blockPos2, rotation.getRotated(Rotation.CLOCKWISE_180)));
                                }
                            }
                        }
                    }
                }
            }
            for (int i = 0; i < layout.height; ++i) {
                for (int i1xx = 0; i1xx < layout.width; ++i1xx) {
                    BlockPos var18 = pos.relative(rotation.rotate(Direction.SOUTH), 8 + (i - this.startY) * 8);
                    var18 = var18.relative(rotation.rotate(Direction.EAST), (i1xx - this.startX) * 8);
                    final boolean flag = nextFloorLayout != null && MansionGrid.isHouse(nextFloorLayout, i1xx, i);
                    if (MansionGrid.isHouse(layout, i1xx, i) && !flag) {
                        if (!MansionGrid.isHouse(layout, i1xx + 1, i)) {
                            final BlockPos blockPos2 = var18.relative(rotation.rotate(Direction.EAST), 6);
                            if (!MansionGrid.isHouse(layout, i1xx, i + 1)) {
                                final BlockPos blockPos3 = blockPos2.relative(rotation.rotate(Direction.SOUTH), 6);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", blockPos3, rotation));
                            }
                            else if (MansionGrid.isHouse(layout, i1xx + 1, i + 1)) {
                                final BlockPos blockPos3 = blockPos2.relative(rotation.rotate(Direction.SOUTH), 5);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", blockPos3, rotation));
                            }
                            if (!MansionGrid.isHouse(layout, i1xx, i - 1)) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", blockPos2, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                            }
                            else if (MansionGrid.isHouse(layout, i1xx + 1, i - 1)) {
                                BlockPos blockPos3 = var18.relative(rotation.rotate(Direction.EAST), 9);
                                blockPos3 = blockPos3.relative(rotation.rotate(Direction.NORTH), 2);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", blockPos3, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }
                        }
                        if (!MansionGrid.isHouse(layout, i1xx - 1, i)) {
                            BlockPos blockPos1x = var18.relative(rotation.rotate(Direction.EAST), 0);
                            blockPos1x = blockPos1x.relative(rotation.rotate(Direction.SOUTH), 0);
                            if (!MansionGrid.isHouse(layout, i1xx, i + 1)) {
                                final BlockPos blockPos3 = blockPos1x.relative(rotation.rotate(Direction.SOUTH), 6);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", blockPos3, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }
                            else if (MansionGrid.isHouse(layout, i1xx - 1, i + 1)) {
                                BlockPos blockPos3 = blockPos1x.relative(rotation.rotate(Direction.SOUTH), 8);
                                blockPos3 = blockPos3.relative(rotation.rotate(Direction.WEST), 3);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", blockPos3, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                            }
                            if (!MansionGrid.isHouse(layout, i1xx, i - 1)) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", blockPos1x, rotation.getRotated(Rotation.CLOCKWISE_180)));
                            }
                            else if (MansionGrid.isHouse(layout, i1xx - 1, i - 1)) {
                                final BlockPos blockPos3 = blockPos1x.relative(rotation.rotate(Direction.SOUTH), 1);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", blockPos3, rotation.getRotated(Rotation.CLOCKWISE_180)));
                            }
                        }
                    }
                }
            }
        }
        
        private void entrance(final List<WoodlandMansionPiece> pieces, final PlacementData data) {
            final Direction direction = data.rotation.rotate(Direction.WEST);
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "entrance", data.position.relative(direction, 9), data.rotation));
            data.position = data.position.relative(data.rotation.rotate(Direction.SOUTH), 16);
        }
        
        private void traverseWallPiece(final List<WoodlandMansionPiece> pieces, final PlacementData data) {
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, data.wallType, data.position.relative(data.rotation.rotate(Direction.EAST), 7), data.rotation));
            data.position = data.position.relative(data.rotation.rotate(Direction.SOUTH), 8);
        }
        
        private void traverseTurn(final List<WoodlandMansionPiece> pieces, final PlacementData data) {
            data.position = data.position.relative(data.rotation.rotate(Direction.SOUTH), -1);
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "wall_corner", data.position, data.rotation));
            data.position = data.position.relative(data.rotation.rotate(Direction.SOUTH), -7);
            data.position = data.position.relative(data.rotation.rotate(Direction.WEST), -6);
            data.rotation = data.rotation.getRotated(Rotation.CLOCKWISE_90);
        }
        
        private void traverseInnerTurn(final List<WoodlandMansionPiece> pieces, final PlacementData data) {
            data.position = data.position.relative(data.rotation.rotate(Direction.SOUTH), 6);
            data.position = data.position.relative(data.rotation.rotate(Direction.EAST), 8);
            data.rotation = data.rotation.getRotated(Rotation.COUNTERCLOCKWISE_90);
        }
        
        private void addRoom1x1(final List<WoodlandMansionPiece> pieces, final BlockPos pos, final Rotation rotation, final Direction direction, final FloorRoomCollection floorRooms) {
            Rotation rotation2 = Rotation.NONE;
            String string = floorRooms.get1x1(this.random);
            if (direction != Direction.EAST) {
                if (direction == Direction.NORTH) {
                    rotation2 = rotation2.getRotated(Rotation.COUNTERCLOCKWISE_90);
                }
                else if (direction == Direction.WEST) {
                    rotation2 = rotation2.getRotated(Rotation.CLOCKWISE_180);
                }
                else if (direction == Direction.SOUTH) {
                    rotation2 = rotation2.getRotated(Rotation.CLOCKWISE_90);
                }
                else {
                    string = floorRooms.get1x1Secret(this.random);
                }
            }
            BlockPos zeroPositionWithTransform = StructureTemplate.getZeroPositionWithTransform(new BlockPos(1, 0, 0), Mirror.NONE, rotation2, 7, 7);
            rotation2 = rotation2.getRotated(rotation);
            zeroPositionWithTransform = zeroPositionWithTransform.rotate(rotation);
            final BlockPos blockPos = pos.offset(zeroPositionWithTransform.getX(), 0, zeroPositionWithTransform.getZ());
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, string, blockPos, rotation2));
        }
        
        private void addRoom1x2(final List<WoodlandMansionPiece> pieces, final BlockPos pos, final Rotation rotation, final Direction frontDirection, final Direction sideDirection, final FloorRoomCollection floorRooms, final boolean isStairs) {
            if (sideDirection == Direction.EAST && frontDirection == Direction.SOUTH) {
                final BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 1);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2SideEntrance(this.random, isStairs), blockPos, rotation));
            }
            else if (sideDirection == Direction.EAST && frontDirection == Direction.NORTH) {
                BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 1);
                blockPos = blockPos.relative(rotation.rotate(Direction.SOUTH), 6);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2SideEntrance(this.random, isStairs), blockPos, rotation, Mirror.LEFT_RIGHT));
            }
            else if (sideDirection == Direction.WEST && frontDirection == Direction.NORTH) {
                BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 7);
                blockPos = blockPos.relative(rotation.rotate(Direction.SOUTH), 6);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2SideEntrance(this.random, isStairs), blockPos, rotation.getRotated(Rotation.CLOCKWISE_180)));
            }
            else if (sideDirection == Direction.WEST && frontDirection == Direction.SOUTH) {
                final BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 7);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2SideEntrance(this.random, isStairs), blockPos, rotation, Mirror.FRONT_BACK));
            }
            else if (sideDirection == Direction.SOUTH && frontDirection == Direction.EAST) {
                final BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 1);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2SideEntrance(this.random, isStairs), blockPos, rotation.getRotated(Rotation.CLOCKWISE_90), Mirror.LEFT_RIGHT));
            }
            else if (sideDirection == Direction.SOUTH && frontDirection == Direction.WEST) {
                final BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 7);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2SideEntrance(this.random, isStairs), blockPos, rotation.getRotated(Rotation.CLOCKWISE_90)));
            }
            else if (sideDirection == Direction.NORTH && frontDirection == Direction.WEST) {
                BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 7);
                blockPos = blockPos.relative(rotation.rotate(Direction.SOUTH), 6);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2SideEntrance(this.random, isStairs), blockPos, rotation.getRotated(Rotation.CLOCKWISE_90), Mirror.FRONT_BACK));
            }
            else if (sideDirection == Direction.NORTH && frontDirection == Direction.EAST) {
                BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 1);
                blockPos = blockPos.relative(rotation.rotate(Direction.SOUTH), 6);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2SideEntrance(this.random, isStairs), blockPos, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
            }
            else if (sideDirection == Direction.SOUTH && frontDirection == Direction.NORTH) {
                BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 1);
                blockPos = blockPos.relative(rotation.rotate(Direction.NORTH), 8);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2FrontEntrance(this.random, isStairs), blockPos, rotation));
            }
            else if (sideDirection == Direction.NORTH && frontDirection == Direction.SOUTH) {
                BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 7);
                blockPos = blockPos.relative(rotation.rotate(Direction.SOUTH), 14);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2FrontEntrance(this.random, isStairs), blockPos, rotation.getRotated(Rotation.CLOCKWISE_180)));
            }
            else if (sideDirection == Direction.WEST && frontDirection == Direction.EAST) {
                final BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 15);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2FrontEntrance(this.random, isStairs), blockPos, rotation.getRotated(Rotation.CLOCKWISE_90)));
            }
            else if (sideDirection == Direction.EAST && frontDirection == Direction.WEST) {
                BlockPos blockPos = pos.relative(rotation.rotate(Direction.WEST), 7);
                blockPos = blockPos.relative(rotation.rotate(Direction.SOUTH), 6);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2FrontEntrance(this.random, isStairs), blockPos, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
            }
            else if (sideDirection == Direction.UP && frontDirection == Direction.EAST) {
                final BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 15);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2Secret(this.random), blockPos, rotation.getRotated(Rotation.CLOCKWISE_90)));
            }
            else if (sideDirection == Direction.UP && frontDirection == Direction.SOUTH) {
                BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 1);
                blockPos = blockPos.relative(rotation.rotate(Direction.NORTH), 0);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get1x2Secret(this.random), blockPos, rotation));
            }
        }
        
        private void addRoom2x2(final List<WoodlandMansionPiece> pieces, final BlockPos pos, final Rotation rotation, final Direction frontDirection, final Direction sideDirection, final FloorRoomCollection floorRooms) {
            int i = 0;
            int i2 = 0;
            Rotation rotation2 = rotation;
            Mirror mirror = Mirror.NONE;
            if (sideDirection == Direction.EAST && frontDirection == Direction.SOUTH) {
                i = -7;
            }
            else if (sideDirection == Direction.EAST && frontDirection == Direction.NORTH) {
                i = -7;
                i2 = 6;
                mirror = Mirror.LEFT_RIGHT;
            }
            else if (sideDirection == Direction.NORTH && frontDirection == Direction.EAST) {
                i = 1;
                i2 = 14;
                rotation2 = rotation.getRotated(Rotation.COUNTERCLOCKWISE_90);
            }
            else if (sideDirection == Direction.NORTH && frontDirection == Direction.WEST) {
                i = 7;
                i2 = 14;
                rotation2 = rotation.getRotated(Rotation.COUNTERCLOCKWISE_90);
                mirror = Mirror.LEFT_RIGHT;
            }
            else if (sideDirection == Direction.SOUTH && frontDirection == Direction.WEST) {
                i = 7;
                i2 = -8;
                rotation2 = rotation.getRotated(Rotation.CLOCKWISE_90);
            }
            else if (sideDirection == Direction.SOUTH && frontDirection == Direction.EAST) {
                i = 1;
                i2 = -8;
                rotation2 = rotation.getRotated(Rotation.CLOCKWISE_90);
                mirror = Mirror.LEFT_RIGHT;
            }
            else if (sideDirection == Direction.WEST && frontDirection == Direction.NORTH) {
                i = 15;
                i2 = 6;
                rotation2 = rotation.getRotated(Rotation.CLOCKWISE_180);
            }
            else if (sideDirection == Direction.WEST && frontDirection == Direction.SOUTH) {
                i = 15;
                mirror = Mirror.FRONT_BACK;
            }
            BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), i);
            blockPos = blockPos.relative(rotation.rotate(Direction.SOUTH), i2);
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get2x2(this.random), blockPos, rotation2, mirror));
        }
        
        private void addRoom2x2Secret(final List<WoodlandMansionPiece> pieces, final BlockPos pos, final Rotation rotation, final FloorRoomCollection floorRooms) {
            final BlockPos blockPos = pos.relative(rotation.rotate(Direction.EAST), 1);
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, floorRooms.get2x2Secret(this.random), blockPos, rotation, Mirror.NONE));
        }
    }
    
    static class PlacementData
    {
        public Rotation rotation;
        public BlockPos position;
        public String wallType;
    }
    
    static class SecondFloorRoomCollection extends FloorRoomCollection
    {
        @Override
        public String get1x1(final RandomSource random) {
            return "1x1_b" + (random.nextInt(5) + 1);
        }
        
        @Override
        public String get1x1Secret(final RandomSource random) {
            return "1x1_as" + (random.nextInt(4) + 1);
        }
        
        @Override
        public String get1x2SideEntrance(final RandomSource random, final boolean isStairs) {
            return isStairs ? "1x2_c_stairs" : ("1x2_c" + (random.nextInt(4) + 1));
        }
        
        @Override
        public String get1x2FrontEntrance(final RandomSource random, final boolean isStairs) {
            return isStairs ? "1x2_d_stairs" : ("1x2_d" + (random.nextInt(5) + 1));
        }
        
        @Override
        public String get1x2Secret(final RandomSource random) {
            return "1x2_se" + (random.nextInt(1) + 1);
        }
        
        @Override
        public String get2x2(final RandomSource random) {
            return "2x2_b" + (random.nextInt(5) + 1);
        }
        
        @Override
        public String get2x2Secret(final RandomSource random) {
            return "2x2_s1";
        }
    }
    
    static class SimpleGrid
    {
        private final int[][] grid;
        final int width;
        final int height;
        private final int valueIfOutside;
        
        public SimpleGrid(final int width, final int height, final int valueIfOutside) {
            this.width = width;
            this.height = height;
            this.valueIfOutside = valueIfOutside;
            this.grid = new int[width][height];
        }
        
        public void set(final int x, final int y, final int value) {
            if (x >= 0 && x < this.width && y >= 0 && y < this.height) {
                this.grid[x][y] = value;
            }
        }
        
        public void set(final int minX, final int minY, final int maxX, final int maxY, final int value) {
            for (int i = minY; i <= maxY; ++i) {
                for (int i2 = minX; i2 <= maxX; ++i2) {
                    this.set(i2, i, value);
                }
            }
        }
        
        public int get(final int x, final int y) {
            return (x >= 0 && x < this.width && y >= 0 && y < this.height) ? this.grid[x][y] : this.valueIfOutside;
        }
        
        public void setif(final int x, final int y, final int oldValue, final int newValue) {
            if (this.get(x, y) == oldValue) {
                this.set(x, y, newValue);
            }
        }
        
        public boolean edgesTo(final int x, final int y, final int expectedValue) {
            return this.get(x - 1, y) == expectedValue || this.get(x + 1, y) == expectedValue || this.get(x, y + 1) == expectedValue || this.get(x, y - 1) == expectedValue;
        }
    }
    
    static class ThirdFloorRoomCollection extends SecondFloorRoomCollection
    {
    }
    
    public static class WoodlandMansionPiece extends TemplateStructurePiece
    {
        public WoodlandMansionPiece(final StructureTemplateManager structureTemplateManager, final String templateName, final BlockPos templatePosition, final Rotation rotation) {
            this(structureTemplateManager, templateName, templatePosition, rotation, Mirror.NONE);
        }
        
        public WoodlandMansionPiece(final StructureTemplateManager structureTemplateManager, final String templateName, final BlockPos templatePosition, final Rotation rotation, final Mirror mirror) {
            super(StructurePieceType.WOODLAND_MANSION_PIECE, 0, structureTemplateManager, makeLocation(templateName), templateName, makeSettings(mirror, rotation), templatePosition);
        }
        
        public WoodlandMansionPiece(final StructureTemplateManager structureTemplateManager, final CompoundTag tag) {
            super(StructurePieceType.WOODLAND_MANSION_PIECE, tag, structureTemplateManager, identifier -> makeSettings(tag.read("Mi", Mirror.LEGACY_CODEC).orElseThrow(), tag.read("Rot", Rotation.LEGACY_CODEC).orElseThrow()));
        }
        
        @Override
        protected Identifier makeTemplateLocation() {
            return makeLocation(super.templateName);
        }
        
        private static Identifier makeLocation(final String name) {
            return Identifier.withDefaultNamespace("woodland_mansion/" + name);
        }
        
        private static StructurePlaceSettings makeSettings(final Mirror mirror, final Rotation rotation) {
            return new StructurePlaceSettings().setIgnoreEntities(true).setRotation(rotation).setMirror(mirror).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.store("Rot", Rotation.LEGACY_CODEC, super.placeSettings.getRotation());
            tag.store("Mi", Mirror.LEGACY_CODEC, super.placeSettings.getMirror());
        }
        
        @Override
        protected void handleDataMarker(final String name, final BlockPos pos, final ServerLevelAccessor level, final RandomSource random, final BoundingBox box) {
            if (name.startsWith("Chest")) {
                final Rotation rotation = super.placeSettings.getRotation();
                BlockState blockState = Blocks.CHEST.defaultBlockState();
                if ("ChestWest".equals(name)) {
                    blockState = ((StateHolder<O, BlockState>)blockState).setValue(ChestBlock.FACING, rotation.rotate(Direction.WEST));
                }
                else if ("ChestEast".equals(name)) {
                    blockState = ((StateHolder<O, BlockState>)blockState).setValue(ChestBlock.FACING, rotation.rotate(Direction.EAST));
                }
                else if ("ChestSouth".equals(name)) {
                    blockState = ((StateHolder<O, BlockState>)blockState).setValue(ChestBlock.FACING, rotation.rotate(Direction.SOUTH));
                }
                else if ("ChestNorth".equals(name)) {
                    blockState = ((StateHolder<O, BlockState>)blockState).setValue(ChestBlock.FACING, rotation.rotate(Direction.NORTH));
                }
                this.createChest(level, box, random, pos, BuiltInLootTables.WOODLAND_MANSION, blockState);
            }
            else {
                final List<Mob> list = new ArrayList<Mob>();
                switch (name) {
                    case "Mage": {
                        list.add(EntityType.EVOKER.create(level.getLevel(), EntitySpawnReason.STRUCTURE));
                        break;
                    }
                    case "Warrior": {
                        list.add(EntityType.VINDICATOR.create(level.getLevel(), EntitySpawnReason.STRUCTURE));
                        break;
                    }
                    case "Group of Allays": {
                        for (int i = level.getRandom().nextInt(3) + 1, i2 = 0; i2 < i; ++i2) {
                            list.add(EntityType.ALLAY.create(level.getLevel(), EntitySpawnReason.STRUCTURE));
                        }
                        break;
                    }
                    default: {
                        return;
                    }
                }
                for (final Mob mob : list) {
                    if (mob != null) {
                        mob.setPersistenceRequired();
                        mob.snapTo(pos, 0.0f, 0.0f);
                        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.STRUCTURE, null);
                        level.addFreshEntityWithPassengers(mob);
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }
}
