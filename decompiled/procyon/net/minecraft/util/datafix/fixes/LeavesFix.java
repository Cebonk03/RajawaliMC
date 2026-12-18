// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Arrays;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.datafix.PackedBitStorage;
import java.util.Objects;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import com.mojang.datafixers.types.Type;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.stream.Collector;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.mojang.datafixers.Typed;
import java.util.Map;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import com.mojang.datafixers.DataFix;

public class LeavesFix extends DataFix
{
    private static final int NORTH_WEST_MASK = 128;
    private static final int WEST_MASK = 64;
    private static final int SOUTH_WEST_MASK = 32;
    private static final int SOUTH_MASK = 16;
    private static final int SOUTH_EAST_MASK = 8;
    private static final int EAST_MASK = 4;
    private static final int NORTH_EAST_MASK = 2;
    private static final int NORTH_MASK = 1;
    private static final int[][] DIRECTIONS;
    private static final int DECAY_DISTANCE = 7;
    private static final int SIZE_BITS = 12;
    private static final int SIZE = 4096;
    static final Object2IntMap<String> LEAVES;
    static final Set<String> LOGS;
    
    public LeavesFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final OpticFinder<?> opticFinder = type.findField("Level");
        final OpticFinder<?> opticFinder2 = opticFinder.type().findField("Sections");
        final Type<?> type2 = opticFinder2.type();
        if (!(type2 instanceof List.ListType)) {
            throw new IllegalStateException("Expecting sections to be a list.");
        }
        final Type<?> element = ((List.ListType)type2).getElement();
        final OpticFinder<?> opticFinder3 = DSL.typeFinder(element);
        return this.fixTypeEverywhereTyped("Leaves fix", type, typed -> typed.updateTyped(opticFinder, typed1 -> {
            final int[] ints = { 0 };
            Typed<?> typed3 = (Typed<?>)typed1.updateTyped(opticFinder1, typed3 -> {
                LeavesSection leavesSection2 = null;
                final Int2ObjectMap<LeavesSection> map = new Int2ObjectOpenHashMap<LeavesSection>((Map<? extends Integer, ? extends LeavesSection>)typed3.getAllTyped(opticFinder2).stream().map(typed4 -> new LeavesSection((Typed<?>)typed4, this.getInputSchema())).collect(Collectors.toMap((Function<? super Object, ?>)Section::getIndex, leavesSection2 -> leavesSection2)));
                if (map.values().stream().allMatch(Section::isSkippable)) {
                    return typed3;
                }
                else {
                    final java.util.List<IntSet> list = (java.util.List<IntSet>)Lists.newArrayList();
                    for (int i = 0; i < 7; ++i) {
                        list.add(new IntOpenHashSet());
                    }
                    map.values().iterator();
                    final ObjectIterator objectIterator;
                    while (objectIterator.hasNext()) {
                        final LeavesSection leavesSection = (LeavesSection)objectIterator.next();
                        if (!leavesSection.isSkippable()) {
                            for (int i2 = 0; i2 < 4096; ++i2) {
                                final int block = leavesSection.getBlock(i2);
                                if (leavesSection.isLog(block)) {
                                    list.get(0).add(leavesSection.getIndex() << 12 | i2);
                                }
                                else if (leavesSection.isLeaf(block)) {
                                    final int x = this.getX(i2);
                                    final int z = this.getZ(i2);
                                    final int n;
                                    ints[n] |= getSideMask(x == 0, x == 15, z == 0, z == 15);
                                }
                            }
                        }
                    }
                    for (int j = 1; j < 7; ++j) {
                        final IntSet set = list.get(j - 1);
                        final IntSet set2 = list.get(j);
                        final IntIterator intIterator = set.iterator();
                        while (intIterator.hasNext()) {
                            final int x2 = intIterator.nextInt();
                            final int z2 = this.getX(x2);
                            final int y = this.getY(x2);
                            final int z3 = this.getZ(x2);
                            final int[][] directions = LeavesFix.DIRECTIONS;
                            int k = 0;
                            for (int length = directions.length; k < length; ++k) {
                                final int[] ints2 = directions[k];
                                final int i3 = z2 + ints2[0];
                                final int i4 = y + ints2[1];
                                final int i5 = z3 + ints2[2];
                                if (i3 >= 0 && i3 <= 15 && i5 >= 0 && i5 <= 15 && i4 >= 0 && i4 <= 255) {
                                    leavesSection2 = map.get(i4 >> 4);
                                    if (leavesSection2 != null && !leavesSection2.isSkippable()) {
                                        final int index = getIndex(i3, i4 & 0xF, i5);
                                        final int block2 = leavesSection2.getBlock(index);
                                        if (leavesSection2.isLeaf(block2)) {
                                            final int distance = leavesSection2.getDistance(block2);
                                            if (distance > j) {
                                                leavesSection2.setDistance(index, block2, j);
                                                set2.add(getIndex(i3, i4, i5));
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    return typed3.updateTyped(opticFinder2, typed4 -> ((LeavesSection)map.get(((Dynamic)typed4.get((OpticFinder)DSL.remainderFinder())).get("Y").asInt(0))).write((Typed<?>)typed4));
                }
            });
            if (ints[0] != 0) {
                typed3 = (Typed<?>)typed3.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
                    final Dynamic<?> dynamic2 = DataFixUtils.orElse(dynamic.get("UpgradeData").result(), dynamic.emptyMap());
                    return dynamic.set("UpgradeData", dynamic2.set("Sides", dynamic.createByte((byte)(dynamic2.get("Sides").asByte((byte)0) | ints[0]))));
                });
            }
            return typed3;
        }));
    }
    
    public static int getIndex(final int x, final int y, final int z) {
        return y << 8 | z << 4 | x;
    }
    
    private int getX(final int index) {
        return index & 0xF;
    }
    
    private int getY(final int index) {
        return index >> 8 & 0xFF;
    }
    
    private int getZ(final int index) {
        return index >> 4 & 0xF;
    }
    
    public static int getSideMask(final boolean west, final boolean east, final boolean north, final boolean south) {
        int i = 0;
        if (north) {
            if (east) {
                i |= 0x2;
            }
            else if (west) {
                i |= 0x80;
            }
            else {
                i |= 0x1;
            }
        }
        else if (south) {
            if (west) {
                i |= 0x20;
            }
            else if (east) {
                i |= 0x8;
            }
            else {
                i |= 0x10;
            }
        }
        else if (east) {
            i |= 0x4;
        }
        else if (west) {
            i |= 0x40;
        }
        return i;
    }
    
    static {
        DIRECTIONS = new int[][] { { -1, 0, 0 }, { 1, 0, 0 }, { 0, -1, 0 }, { 0, 1, 0 }, { 0, 0, -1 }, { 0, 0, 1 } };
        LEAVES = DataFixUtils.make((Object2IntOpenHashMap)new Object2IntOpenHashMap(), map -> {
            map.put("minecraft:acacia_leaves", 0);
            map.put("minecraft:birch_leaves", 1);
            map.put("minecraft:dark_oak_leaves", 2);
            map.put("minecraft:jungle_leaves", 3);
            map.put("minecraft:oak_leaves", 4);
            map.put("minecraft:spruce_leaves", 5);
            return;
        });
        LOGS = ImmutableSet.of("minecraft:acacia_bark", "minecraft:birch_bark", "minecraft:dark_oak_bark", "minecraft:jungle_bark", "minecraft:oak_bark", "minecraft:spruce_bark", "minecraft:acacia_log", "minecraft:birch_log", "minecraft:dark_oak_log", "minecraft:jungle_log", "minecraft:oak_log", "minecraft:spruce_log", "minecraft:stripped_acacia_log", "minecraft:stripped_birch_log", "minecraft:stripped_dark_oak_log", "minecraft:stripped_jungle_log", "minecraft:stripped_oak_log", "minecraft:stripped_spruce_log");
    }
    
    public static final class LeavesSection extends Section
    {
        private static final String PERSISTENT = "persistent";
        private static final String DECAYABLE = "decayable";
        private static final String DISTANCE = "distance";
        private IntSet leaveIds;
        private IntSet logIds;
        private Int2IntMap stateToIdMap;
        
        public LeavesSection(final Typed<?> data, final Schema schema) {
            super(data, schema);
        }
        
        @Override
        protected boolean skippable() {
            this.leaveIds = new IntOpenHashSet();
            this.logIds = new IntOpenHashSet();
            this.stateToIdMap = new Int2IntOpenHashMap();
            for (int i = 0; i < super.palette.size(); ++i) {
                final Dynamic<?> dynamic = super.palette.get(i);
                final String string = dynamic.get("Name").asString("");
                if (LeavesFix.LEAVES.containsKey(string)) {
                    final boolean flag = Objects.equals(dynamic.get("Properties").get("decayable").asString(""), "false");
                    this.leaveIds.add(i);
                    this.stateToIdMap.put(this.getStateId(string, flag, 7), i);
                    super.palette.set(i, this.makeLeafTag(dynamic, string, flag, 7));
                }
                if (LeavesFix.LOGS.contains(string)) {
                    this.logIds.add(i);
                }
            }
            return this.leaveIds.isEmpty() && this.logIds.isEmpty();
        }
        
        private Dynamic<?> makeLeafTag(final Dynamic<?> dynamic, final String name, final boolean persistent, final int distance) {
            Dynamic<?> dynamic2 = dynamic.emptyMap();
            dynamic2 = dynamic2.set("persistent", dynamic2.createString(persistent ? "true" : "false"));
            dynamic2 = dynamic2.set("distance", dynamic2.createString(Integer.toString(distance)));
            Dynamic<?> dynamic3 = dynamic.emptyMap();
            dynamic3 = dynamic3.set("Properties", dynamic2);
            return dynamic3.set("Name", dynamic3.createString(name));
        }
        
        public boolean isLog(final int id) {
            return this.logIds.contains(id);
        }
        
        public boolean isLeaf(final int id) {
            return this.leaveIds.contains(id);
        }
        
        int getDistance(final int index) {
            return this.isLog(index) ? 0 : Integer.parseInt(super.palette.get(index).get("Properties").get("distance").asString(""));
        }
        
        void setDistance(final int index, final int block, final int distance) {
            final Dynamic<?> dynamic = super.palette.get(block);
            final String string = dynamic.get("Name").asString("");
            final boolean flag = Objects.equals(dynamic.get("Properties").get("persistent").asString(""), "true");
            final int stateId = this.getStateId(string, flag, distance);
            if (!this.stateToIdMap.containsKey(stateId)) {
                final int size = super.palette.size();
                this.leaveIds.add(size);
                this.stateToIdMap.put(stateId, size);
                super.palette.add(this.makeLeafTag(dynamic, string, flag, distance));
            }
            final int size = this.stateToIdMap.get(stateId);
            if (1 << super.storage.getBits() <= size) {
                final PackedBitStorage packedBitStorage = new PackedBitStorage(super.storage.getBits() + 1, 4096);
                for (int i = 0; i < 4096; ++i) {
                    packedBitStorage.set(i, super.storage.get(i));
                }
                super.storage = packedBitStorage;
            }
            super.storage.set(index, size);
        }
    }
    
    public abstract static class Section
    {
        protected static final String BLOCK_STATES_TAG = "BlockStates";
        protected static final String NAME_TAG = "Name";
        protected static final String PROPERTIES_TAG = "Properties";
        private final Type<Pair<String, Dynamic<?>>> blockStateType;
        protected final OpticFinder<java.util.List<Pair<String, Dynamic<?>>>> paletteFinder;
        protected final java.util.List<Dynamic<?>> palette;
        protected final int index;
        protected PackedBitStorage storage;
        
        public Section(final Typed<?> data, final Schema schema) {
            this.blockStateType = DSL.named(References.BLOCK_STATE.typeName(), DSL.remainderType());
            this.paletteFinder = DSL.fieldFinder("Palette", (Type<java.util.List<Pair<String, Dynamic<?>>>>)DSL.list(this.blockStateType));
            if (!Objects.equals(schema.getType(References.BLOCK_STATE), this.blockStateType)) {
                throw new IllegalStateException("Block state type is not what was expected.");
            }
            final Optional<java.util.List<Pair<String, Dynamic<?>>>> optional = data.getOptional((OpticFinder)this.paletteFinder);
            this.palette = optional.map(list -> list.stream().map(Pair::getSecond).collect(Collectors.toList())).orElse((java.util.List<Dynamic<?>>)ImmutableList.of());
            final Dynamic<?> dynamic = (Dynamic<?>)data.get((OpticFinder)DSL.remainderFinder());
            this.index = dynamic.get("Y").asInt(0);
            this.readStorage(dynamic);
        }
        
        protected void readStorage(final Dynamic<?> data) {
            if (this.skippable()) {
                this.storage = null;
            }
            else {
                final long[] longs = data.get("BlockStates").asLongStream().toArray();
                final int max = Math.max(4, DataFixUtils.ceillog2(this.palette.size()));
                this.storage = new PackedBitStorage(max, 4096, longs);
            }
        }
        
        public Typed<?> write(final Typed<?> data) {
            return (Typed<?>)(this.isSkippable() ? data : data.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.set("BlockStates", dynamic.createLongList(Arrays.stream(this.storage.getRaw())))).set((OpticFinder)this.paletteFinder, (Object)this.palette.stream().map(dynamic -> Pair.of(References.BLOCK_STATE.typeName(), dynamic)).collect((Collector<? super Object, ?, java.util.List<? super Object>>)Collectors.toList())));
        }
        
        public boolean isSkippable() {
            return this.storage == null;
        }
        
        public int getBlock(final int index) {
            return this.storage.get(index);
        }
        
        protected int getStateId(final String name, final boolean persistent, final int distance) {
            return LeavesFix.LEAVES.get((Object)name) << 5 | (persistent ? 16 : 0) | distance;
        }
        
        int getIndex() {
            return this.index;
        }
        
        protected abstract boolean skippable();
    }
}
