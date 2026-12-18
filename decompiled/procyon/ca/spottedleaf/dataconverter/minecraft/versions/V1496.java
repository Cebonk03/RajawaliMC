// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import com.mojang.datafixers.DataFixUtils;
import net.minecraft.util.datafix.PackedBitStorage;
import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import it.unimi.dsi.fastutil.ints.IntIterator;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.Types;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Set;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

public final class V1496
{
    private static final int VERSION = 1496;
    private static final int[][] DIRECTIONS;
    private static final Object2IntOpenHashMap<String> LEAVES_TO_ID;
    private static final Set<String> LOGS;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1496) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType level = data.getMap("Level");
                if (level == null) {
                    return null;
                }
                final ListType sectionsNBT = level.getList("Sections", ObjectType.MAP);
                if (sectionsNBT == null) {
                    return null;
                }
                int newSides = 0;
                final LeavesSection[] sections = new LeavesSection[16];
                boolean skippable = true;
                for (int i = 0, len = sectionsNBT.size(); i < len; ++i) {
                    final LeavesSection section = new LeavesSection(sectionsNBT.getMap(i));
                    sections[section.sectionY] = section;
                    skippable &= section.isSkippable();
                }
                if (skippable) {
                    return null;
                }
                final IntOpenHashSet[] positionsByDistance = new IntOpenHashSet[7];
                for (int j = 0; j < positionsByDistance.length; ++j) {
                    positionsByDistance[j] = new IntOpenHashSet();
                }
                for (final LeavesSection section2 : sections) {
                    if (section2 != null) {
                        if (!section2.isSkippable()) {
                            for (int index = 0; index < 4096; ++index) {
                                final int block = section2.getBlock(index);
                                if (section2.isLog(block)) {
                                    positionsByDistance[0].add(section2.getSectionY() << 12 | index);
                                }
                                else if (section2.isLeaf(block)) {
                                    final int x = V1496.getX(index);
                                    final int z = V1496.getZ(index);
                                    newSides |= V1496.getSideMask(x == 0, x == 15, z == 0, z == 15);
                                }
                            }
                        }
                    }
                }
                for (int distance = 1; distance < 7; ++distance) {
                    final IntOpenHashSet positionsLess = positionsByDistance[distance - 1];
                    final IntOpenHashSet positionsEqual = positionsByDistance[distance];
                    final IntIterator iterator = positionsLess.iterator();
                    while (iterator.hasNext()) {
                        final int position = iterator.nextInt();
                        final int fromX = V1496.getX(position);
                        final int fromY = V1496.getY(position);
                        final int fromZ = V1496.getZ(position);
                        for (final int[] direction : V1496.DIRECTIONS) {
                            final int toX = fromX + direction[0];
                            final int toY = fromY + direction[1];
                            final int toZ = fromZ + direction[2];
                            if (toX >= 0 && toX <= 15 && toZ >= 0 && toZ <= 15 && toY >= 0) {
                                if (toY <= 255) {
                                    final LeavesSection toSection = sections[toY >> 4];
                                    if (toSection != null) {
                                        if (!toSection.isSkippable()) {
                                            final int sectionLocalIndex = V1496.getIndex(toX, toY & 0xF, toZ);
                                            final int toBlock = toSection.getBlock(sectionLocalIndex);
                                            if (toSection.isLeaf(toBlock)) {
                                                final int newDistance = toSection.getDistance(toBlock);
                                                if (newDistance > distance) {
                                                    toSection.setDistance(sectionLocalIndex, toBlock, distance);
                                                    positionsEqual.add(V1496.getIndex(toX, toY, toZ));
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                for (int j = 0, len2 = sectionsNBT.size(); j < len2; ++j) {
                    final MapType sectionNBT = sectionsNBT.getMap(j);
                    final int y = sectionNBT.getInt("Y");
                    final LeavesSection section3 = sections[y];
                    section3.writeInto(sectionNBT);
                }
                if (newSides != 0) {
                    MapType upgradeData = level.getMap("UpgradeData");
                    if (upgradeData == null) {
                        level.setMap("UpgradeData", upgradeData = Types.NBT.createEmptyMap());
                    }
                    upgradeData.setByte("Sides", (byte)(upgradeData.getByte("Sides") | newSides));
                }
                return null;
            }
        });
    }
    
    public static int getIndex(final int x, final int y, final int z) {
        return y << 8 | z << 4 | x;
    }
    
    public static int getX(final int index) {
        return index & 0xF;
    }
    
    public static int getY(final int index) {
        return index >> 8 & 0xFF;
    }
    
    public static int getZ(final int index) {
        return index >> 4 & 0xF;
    }
    
    public static int getSideMask(final boolean noLeft, final boolean noRight, final boolean noBack, final boolean noForward) {
        int ret;
        if (noBack) {
            if (noRight) {
                ret = 2;
            }
            else if (noLeft) {
                ret = 128;
            }
            else {
                ret = 1;
            }
        }
        else if (noForward) {
            if (noLeft) {
                ret = 32;
            }
            else if (noRight) {
                ret = 8;
            }
            else {
                ret = 16;
            }
        }
        else if (noRight) {
            ret = 4;
        }
        else if (noLeft) {
            ret = 64;
        }
        else {
            ret = 0;
        }
        return ret;
    }
    
    private V1496() {
    }
    
    static {
        DIRECTIONS = new int[][] { { -1, 0, 0 }, { 1, 0, 0 }, { 0, -1, 0 }, { 0, 1, 0 }, { 0, 0, -1 }, { 0, 0, 1 } };
        (LEAVES_TO_ID = new Object2IntOpenHashMap<String>()).put("minecraft:acacia_leaves", 0);
        V1496.LEAVES_TO_ID.put("minecraft:birch_leaves", 1);
        V1496.LEAVES_TO_ID.put("minecraft:dark_oak_leaves", 2);
        V1496.LEAVES_TO_ID.put("minecraft:jungle_leaves", 3);
        V1496.LEAVES_TO_ID.put("minecraft:oak_leaves", 4);
        V1496.LEAVES_TO_ID.put("minecraft:spruce_leaves", 5);
        LOGS = new HashSet<String>(Arrays.asList("minecraft:acacia_bark", "minecraft:birch_bark", "minecraft:dark_oak_bark", "minecraft:jungle_bark", "minecraft:oak_bark", "minecraft:spruce_bark", "minecraft:acacia_log", "minecraft:birch_log", "minecraft:dark_oak_log", "minecraft:jungle_log", "minecraft:oak_log", "minecraft:spruce_log", "minecraft:stripped_acacia_log", "minecraft:stripped_birch_log", "minecraft:stripped_dark_oak_log", "minecraft:stripped_jungle_log", "minecraft:stripped_oak_log", "minecraft:stripped_spruce_log"));
    }
    
    public abstract static class Section
    {
        protected final ListType palette;
        protected final int sectionY;
        protected PackedBitStorage storage;
        
        public Section(final MapType section) {
            this.palette = section.getList("Palette", ObjectType.MAP);
            this.sectionY = section.getInt("Y");
            this.readStorage(section);
        }
        
        protected void readStorage(final MapType section) {
            if (this.initSkippable()) {
                this.storage = null;
            }
            else {
                final long[] states = section.getLongs("BlockStates");
                final int bits = Math.max(4, DataFixUtils.ceillog2(this.palette.size()));
                this.storage = new PackedBitStorage(bits, 4096, states);
            }
        }
        
        public void writeInto(final MapType section) {
            if (this.isSkippable()) {
                return;
            }
            section.setList("Palette", this.palette);
            section.setLongs("BlockStates", this.storage.getRaw());
        }
        
        public boolean isSkippable() {
            return this.storage == null;
        }
        
        public int getBlock(final int index) {
            return this.storage.get(index);
        }
        
        protected int getStateId(final String name, final boolean persistent, final int distance) {
            return V1496.LEAVES_TO_ID.getInt(name) << 5 | (persistent ? 16 : 0) | distance;
        }
        
        protected int getSectionY() {
            return this.sectionY;
        }
        
        protected abstract boolean initSkippable();
    }
    
    public static final class LeavesSection extends Section
    {
        private IntOpenHashSet leaveIds;
        private IntOpenHashSet logIds;
        private Int2IntOpenHashMap stateToIdMap;
        
        public LeavesSection(final MapType section) {
            super(section);
        }
        
        @Override
        protected boolean initSkippable() {
            this.leaveIds = new IntOpenHashSet();
            this.logIds = new IntOpenHashSet();
            (this.stateToIdMap = new Int2IntOpenHashMap()).defaultReturnValue(-1);
            for (int i = 0; i < super.palette.size(); ++i) {
                final MapType blockState = super.palette.getMap(i);
                final String name = blockState.getString("Name", "");
                if (V1496.LEAVES_TO_ID.containsKey(name)) {
                    final MapType properties = blockState.getMap("Properties");
                    final boolean notDecayable = properties != null && "false".equals(properties.getString("decayable"));
                    this.leaveIds.add(i);
                    this.stateToIdMap.put(this.getStateId(name, notDecayable, 7), i);
                    super.palette.setMap(i, this.makeNewLeafTag(name, notDecayable, 7));
                }
                if (V1496.LOGS.contains(name)) {
                    this.logIds.add(i);
                }
            }
            return this.leaveIds.isEmpty() && this.logIds.isEmpty();
        }
        
        private MapType makeNewLeafTag(final String name, final boolean notDecayable, final int distance) {
            final MapType properties = Types.NBT.createEmptyMap();
            final MapType ret = Types.NBT.createEmptyMap();
            ret.setString("Name", name);
            ret.setMap("Properties", properties);
            properties.setString("persistent", Boolean.toString(notDecayable));
            properties.setString("distance", Integer.toString(distance));
            return ret;
        }
        
        public boolean isLog(final int id) {
            return this.logIds.contains(id);
        }
        
        public boolean isLeaf(final int id) {
            return this.leaveIds.contains(id);
        }
        
        private int getDistance(final int id) {
            if (this.isLog(id)) {
                return 0;
            }
            return Integer.parseInt(super.palette.getMap(id).getMap("Properties").getString("distance"));
        }
        
        private void setDistance(final int index, final int id, final int distance) {
            final MapType state = super.palette.getMap(id);
            final String name = state.getString("Name");
            final boolean persistent = "true".equals(state.getMap("Properties").getString("persistent"));
            final int newState = this.getStateId(name, persistent, distance);
            int newStateId;
            if ((newStateId = this.stateToIdMap.get(newState)) == -1) {
                newStateId = super.palette.size();
                this.leaveIds.add(newStateId);
                this.stateToIdMap.put(newState, newStateId);
                super.palette.addMap(this.makeNewLeafTag(name, persistent, distance));
            }
            if (1 << super.storage.getBits() <= newStateId) {
                final PackedBitStorage newStorage = new PackedBitStorage(super.storage.getBits() + 1, 4096);
                for (int i = 0; i < 4096; ++i) {
                    newStorage.set(i, super.storage.get(i));
                }
                super.storage = newStorage;
            }
            super.storage.set(index, newStateId);
        }
    }
}
