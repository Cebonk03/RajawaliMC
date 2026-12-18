// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.stream.Stream;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.Arrays;
import net.minecraft.util.datafix.PackedBitStorage;
import java.util.function.Supplier;
import java.nio.ByteBuffer;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import java.util.Set;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import com.mojang.datafixers.DataFixUtils;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Objects;
import java.util.HashMap;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Map;
import java.util.BitSet;
import com.mojang.logging.LogUtils;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import java.util.Optional;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import org.slf4j.Logger;
import com.mojang.datafixers.DataFix;

public class ChunkPalettedStorageFix extends DataFix
{
    private static final int NORTH_WEST_MASK = 128;
    private static final int WEST_MASK = 64;
    private static final int SOUTH_WEST_MASK = 32;
    private static final int SOUTH_MASK = 16;
    private static final int SOUTH_EAST_MASK = 8;
    private static final int EAST_MASK = 4;
    private static final int NORTH_EAST_MASK = 2;
    private static final int NORTH_MASK = 1;
    static final Logger LOGGER;
    private static final int SIZE = 4096;
    
    public ChunkPalettedStorageFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public static String getName(final Dynamic<?> data) {
        return data.get("Name").asString("");
    }
    
    public static String getProperty(final Dynamic<?> data, final String key) {
        return data.get("Properties").get(key).asString("");
    }
    
    public static int idFor(final CrudeIncrementalIntIdentityHashBiMap<Dynamic<?>> palette, final Dynamic<?> data) {
        int id = palette.getId(data);
        if (id == -1) {
            id = palette.add(data);
        }
        return id;
    }
    
    private Dynamic<?> fix(final Dynamic<?> dynamic) {
        final Optional<? extends Dynamic<?>> optional = dynamic.get("Level").result();
        return (optional.isPresent() && ((Dynamic)optional.get()).get("Sections").asStreamOpt().result().isPresent()) ? dynamic.set("Level", new UpgradeChunk((Dynamic<?>)optional.get()).write()) : dynamic;
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final Type<?> type2 = this.getOutputSchema().getType(References.CHUNK);
        return this.writeFixAndRead("ChunkPalettedStorageFix", type, type2, this::fix);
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
        LOGGER = LogUtils.getLogger();
    }
    
    static class DataLayer
    {
        private static final int SIZE = 2048;
        private static final int NIBBLE_SIZE = 4;
        private final byte[] data;
        
        public DataLayer() {
            this.data = new byte[2048];
        }
        
        public DataLayer(final byte[] data) {
            this.data = data;
            if (data.length != 2048) {
                throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + data.length);
            }
        }
        
        public int get(final int x, final int y, final int z) {
            final int position = this.getPosition(y << 8 | z << 4 | x);
            return this.isFirst(y << 8 | z << 4 | x) ? (this.data[position] & 0xF) : (this.data[position] >> 4 & 0xF);
        }
        
        private boolean isFirst(final int packedPos) {
            return (packedPos & 0x1) == 0x0;
        }
        
        private int getPosition(final int packedPos) {
            return packedPos >> 1;
        }
    }
    
    public enum Direction
    {
        DOWN(AxisDirection.NEGATIVE, Axis.Y), 
        UP(AxisDirection.POSITIVE, Axis.Y), 
        NORTH(AxisDirection.NEGATIVE, Axis.Z), 
        SOUTH(AxisDirection.POSITIVE, Axis.Z), 
        WEST(AxisDirection.NEGATIVE, Axis.X), 
        EAST(AxisDirection.POSITIVE, Axis.X);
        
        private final Axis axis;
        private final AxisDirection axisDirection;
        
        private Direction(final AxisDirection axisDirection, final Axis axis) {
            this.axis = axis;
            this.axisDirection = axisDirection;
        }
        
        public AxisDirection getAxisDirection() {
            return this.axisDirection;
        }
        
        public Axis getAxis() {
            return this.axis;
        }
        
        public enum Axis
        {
            X, 
            Y, 
            Z;
        }
        
        public enum AxisDirection
        {
            POSITIVE(1), 
            NEGATIVE(-1);
            
            private final int step;
            
            private AxisDirection(final int step) {
                this.step = step;
            }
            
            public int getStep() {
                return this.step;
            }
        }
    }
    
    static class MappingConstants
    {
        static final BitSet VIRTUAL;
        static final BitSet FIX;
        static final Dynamic<?> PUMPKIN;
        static final Dynamic<?> SNOWY_PODZOL;
        static final Dynamic<?> SNOWY_GRASS;
        static final Dynamic<?> SNOWY_MYCELIUM;
        static final Dynamic<?> UPPER_SUNFLOWER;
        static final Dynamic<?> UPPER_LILAC;
        static final Dynamic<?> UPPER_TALL_GRASS;
        static final Dynamic<?> UPPER_LARGE_FERN;
        static final Dynamic<?> UPPER_ROSE_BUSH;
        static final Dynamic<?> UPPER_PEONY;
        static final Map<String, Dynamic<?>> FLOWER_POT_MAP;
        static final Map<String, Dynamic<?>> SKULL_MAP;
        static final Map<String, Dynamic<?>> DOOR_MAP;
        static final Map<String, Dynamic<?>> NOTE_BLOCK_MAP;
        private static final Int2ObjectMap<String> DYE_COLOR_MAP;
        static final Map<String, Dynamic<?>> BED_BLOCK_MAP;
        static final Map<String, Dynamic<?>> BANNER_BLOCK_MAP;
        static final Dynamic<?> AIR;
        
        private MappingConstants() {
        }
        
        private static void mapSkull(final Map<String, Dynamic<?>> map, final int id, final String skullType, final String suffix) {
            map.put(id + "north", ExtraDataFixUtils.blockState("minecraft:" + skullType + "_wall_" + suffix, Map.of("facing", "north")));
            map.put(id + "east", ExtraDataFixUtils.blockState("minecraft:" + skullType + "_wall_" + suffix, Map.of("facing", "east")));
            map.put(id + "south", ExtraDataFixUtils.blockState("minecraft:" + skullType + "_wall_" + suffix, Map.of("facing", "south")));
            map.put(id + "west", ExtraDataFixUtils.blockState("minecraft:" + skullType + "_wall_" + suffix, Map.of("facing", "west")));
            for (int i = 0; i < 16; ++i) {
                map.put("" + id + i, ExtraDataFixUtils.blockState("minecraft:" + skullType + "_" + suffix, Map.of("rotation", String.valueOf(i))));
            }
        }
        
        private static void mapDoor(final Map<String, Dynamic<?>> map, final String doorId) {
            final String string = "minecraft:" + doorId;
            map.put("minecraft:" + doorId + "eastlowerleftfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "eastlowerleftfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "eastlowerlefttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "eastlowerlefttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "eastlowerrightfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "eastlowerrightfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "eastlowerrighttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "eastlowerrighttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "eastupperleftfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "eastupperleftfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "eastupperlefttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "eastupperlefttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "eastupperrightfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "eastupperrightfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "eastupperrighttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "eastupperrighttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "northlowerleftfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "northlowerleftfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "northlowerlefttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "northlowerlefttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "northlowerrightfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "northlowerrightfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "northlowerrighttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "northlowerrighttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "northupperleftfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "northupperleftfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "northupperlefttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "northupperlefttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "northupperrightfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "northupperrightfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "northupperrighttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "northupperrighttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "southlowerleftfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "southlowerleftfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "southlowerlefttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "southlowerlefttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "southlowerrightfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "southlowerrightfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "southlowerrighttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "southlowerrighttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "southupperleftfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "southupperleftfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "southupperlefttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "southupperlefttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "southupperrightfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "southupperrightfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "southupperrighttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "southupperrighttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "westlowerleftfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "westlowerleftfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "westlowerlefttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "westlowerlefttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "westlowerrightfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "westlowerrightfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "westlowerrighttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "westlowerrighttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "westupperleftfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "westupperleftfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "westupperlefttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "westupperlefttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "true", "powered", "true")));
            map.put("minecraft:" + doorId + "westupperrightfalsefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "false", "powered", "false")));
            map.put("minecraft:" + doorId + "westupperrightfalsetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "false", "powered", "true")));
            map.put("minecraft:" + doorId + "westupperrighttruefalse", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "true", "powered", "false")));
            map.put("minecraft:" + doorId + "westupperrighttruetrue", ExtraDataFixUtils.blockState(string, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "true", "powered", "true")));
        }
        
        private static void addBeds(final Map<String, Dynamic<?>> map, final int id, final String bedColor) {
            map.put("southfalsefoot" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "south", "occupied", "false", "part", "foot")));
            map.put("westfalsefoot" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "west", "occupied", "false", "part", "foot")));
            map.put("northfalsefoot" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "north", "occupied", "false", "part", "foot")));
            map.put("eastfalsefoot" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "east", "occupied", "false", "part", "foot")));
            map.put("southfalsehead" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "south", "occupied", "false", "part", "head")));
            map.put("westfalsehead" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "west", "occupied", "false", "part", "head")));
            map.put("northfalsehead" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "north", "occupied", "false", "part", "head")));
            map.put("eastfalsehead" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "east", "occupied", "false", "part", "head")));
            map.put("southtruehead" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "south", "occupied", "true", "part", "head")));
            map.put("westtruehead" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "west", "occupied", "true", "part", "head")));
            map.put("northtruehead" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "north", "occupied", "true", "part", "head")));
            map.put("easttruehead" + id, ExtraDataFixUtils.blockState("minecraft:" + bedColor + "_bed", Map.of("facing", "east", "occupied", "true", "part", "head")));
        }
        
        private static void addBanners(final Map<String, Dynamic<?>> map, final int id, final String bannerColor) {
            for (int i = 0; i < 16; ++i) {
                map.put(i + "_" + id, ExtraDataFixUtils.blockState("minecraft:" + bannerColor + "_banner", Map.of("rotation", String.valueOf(i))));
            }
            map.put("north_" + id, ExtraDataFixUtils.blockState("minecraft:" + bannerColor + "_wall_banner", Map.of("facing", "north")));
            map.put("south_" + id, ExtraDataFixUtils.blockState("minecraft:" + bannerColor + "_wall_banner", Map.of("facing", "south")));
            map.put("west_" + id, ExtraDataFixUtils.blockState("minecraft:" + bannerColor + "_wall_banner", Map.of("facing", "west")));
            map.put("east_" + id, ExtraDataFixUtils.blockState("minecraft:" + bannerColor + "_wall_banner", Map.of("facing", "east")));
        }
        
        static {
            VIRTUAL = new BitSet(256);
            FIX = new BitSet(256);
            PUMPKIN = ExtraDataFixUtils.blockState("minecraft:pumpkin");
            SNOWY_PODZOL = ExtraDataFixUtils.blockState("minecraft:podzol", Map.of("snowy", "true"));
            SNOWY_GRASS = ExtraDataFixUtils.blockState("minecraft:grass_block", Map.of("snowy", "true"));
            SNOWY_MYCELIUM = ExtraDataFixUtils.blockState("minecraft:mycelium", Map.of("snowy", "true"));
            UPPER_SUNFLOWER = ExtraDataFixUtils.blockState("minecraft:sunflower", Map.of("half", "upper"));
            UPPER_LILAC = ExtraDataFixUtils.blockState("minecraft:lilac", Map.of("half", "upper"));
            UPPER_TALL_GRASS = ExtraDataFixUtils.blockState("minecraft:tall_grass", Map.of("half", "upper"));
            UPPER_LARGE_FERN = ExtraDataFixUtils.blockState("minecraft:large_fern", Map.of("half", "upper"));
            UPPER_ROSE_BUSH = ExtraDataFixUtils.blockState("minecraft:rose_bush", Map.of("half", "upper"));
            UPPER_PEONY = ExtraDataFixUtils.blockState("minecraft:peony", Map.of("half", "upper"));
            FLOWER_POT_MAP = DataFixUtils.make((Map<String, Dynamic<?>>)Maps.newHashMap(), map -> {
                map.put("minecraft:air0", ExtraDataFixUtils.blockState("minecraft:flower_pot"));
                map.put("minecraft:red_flower0", ExtraDataFixUtils.blockState("minecraft:potted_poppy"));
                map.put("minecraft:red_flower1", ExtraDataFixUtils.blockState("minecraft:potted_blue_orchid"));
                map.put("minecraft:red_flower2", ExtraDataFixUtils.blockState("minecraft:potted_allium"));
                map.put("minecraft:red_flower3", ExtraDataFixUtils.blockState("minecraft:potted_azure_bluet"));
                map.put("minecraft:red_flower4", ExtraDataFixUtils.blockState("minecraft:potted_red_tulip"));
                map.put("minecraft:red_flower5", ExtraDataFixUtils.blockState("minecraft:potted_orange_tulip"));
                map.put("minecraft:red_flower6", ExtraDataFixUtils.blockState("minecraft:potted_white_tulip"));
                map.put("minecraft:red_flower7", ExtraDataFixUtils.blockState("minecraft:potted_pink_tulip"));
                map.put("minecraft:red_flower8", ExtraDataFixUtils.blockState("minecraft:potted_oxeye_daisy"));
                map.put("minecraft:yellow_flower0", ExtraDataFixUtils.blockState("minecraft:potted_dandelion"));
                map.put("minecraft:sapling0", ExtraDataFixUtils.blockState("minecraft:potted_oak_sapling"));
                map.put("minecraft:sapling1", ExtraDataFixUtils.blockState("minecraft:potted_spruce_sapling"));
                map.put("minecraft:sapling2", ExtraDataFixUtils.blockState("minecraft:potted_birch_sapling"));
                map.put("minecraft:sapling3", ExtraDataFixUtils.blockState("minecraft:potted_jungle_sapling"));
                map.put("minecraft:sapling4", ExtraDataFixUtils.blockState("minecraft:potted_acacia_sapling"));
                map.put("minecraft:sapling5", ExtraDataFixUtils.blockState("minecraft:potted_dark_oak_sapling"));
                map.put("minecraft:red_mushroom0", ExtraDataFixUtils.blockState("minecraft:potted_red_mushroom"));
                map.put("minecraft:brown_mushroom0", ExtraDataFixUtils.blockState("minecraft:potted_brown_mushroom"));
                map.put("minecraft:deadbush0", ExtraDataFixUtils.blockState("minecraft:potted_dead_bush"));
                map.put("minecraft:tallgrass2", ExtraDataFixUtils.blockState("minecraft:potted_fern"));
                map.put("minecraft:cactus0", ExtraDataFixUtils.blockState("minecraft:potted_cactus"));
                return;
            });
            SKULL_MAP = DataFixUtils.make((Map<String, Dynamic<?>>)Maps.newHashMap(), map -> {
                mapSkull(map, 0, "skeleton", "skull");
                mapSkull(map, 1, "wither_skeleton", "skull");
                mapSkull(map, 2, "zombie", "head");
                mapSkull(map, 3, "player", "head");
                mapSkull(map, 4, "creeper", "head");
                mapSkull(map, 5, "dragon", "head");
                return;
            });
            DOOR_MAP = DataFixUtils.make((Map<String, Dynamic<?>>)Maps.newHashMap(), map -> {
                mapDoor(map, "oak_door");
                mapDoor(map, "iron_door");
                mapDoor(map, "spruce_door");
                mapDoor(map, "birch_door");
                mapDoor(map, "jungle_door");
                mapDoor(map, "acacia_door");
                mapDoor(map, "dark_oak_door");
                return;
            });
            NOTE_BLOCK_MAP = DataFixUtils.make((Map<String, Dynamic<?>>)Maps.newHashMap(), map -> {
                for (int i = 0; i < 26; ++i) {
                    map.put("true" + i, ExtraDataFixUtils.blockState("minecraft:note_block", Map.of("powered", "true", "note", String.valueOf(i))));
                    map.put("false" + i, ExtraDataFixUtils.blockState("minecraft:note_block", Map.of("powered", "false", "note", String.valueOf(i))));
                }
                return;
            });
            DYE_COLOR_MAP = DataFixUtils.make((Int2ObjectOpenHashMap)new Int2ObjectOpenHashMap(), map -> {
                map.put(0, "white");
                map.put(1, "orange");
                map.put(2, "magenta");
                map.put(3, "light_blue");
                map.put(4, "yellow");
                map.put(5, "lime");
                map.put(6, "pink");
                map.put(7, "gray");
                map.put(8, "light_gray");
                map.put(9, "cyan");
                map.put(10, "purple");
                map.put(11, "blue");
                map.put(12, "brown");
                map.put(13, "green");
                map.put(14, "red");
                map.put(15, "black");
                return;
            });
            BED_BLOCK_MAP = DataFixUtils.make((Map<String, Dynamic<?>>)Maps.newHashMap(), map -> {
                MappingConstants.DYE_COLOR_MAP.int2ObjectEntrySet().iterator();
                final ObjectIterator objectIterator;
                while (objectIterator.hasNext()) {
                    final Int2ObjectMap.Entry entry = (Int2ObjectMap.Entry)objectIterator.next();
                    if (!Objects.equals(entry.getValue(), "red")) {
                        addBeds(map, entry.getIntKey(), (String)entry.getValue());
                    }
                }
                return;
            });
            BANNER_BLOCK_MAP = DataFixUtils.make((Map<String, Dynamic<?>>)Maps.newHashMap(), map -> {
                MappingConstants.DYE_COLOR_MAP.int2ObjectEntrySet().iterator();
                final ObjectIterator objectIterator2;
                while (objectIterator2.hasNext()) {
                    final Int2ObjectMap.Entry entry2 = (Int2ObjectMap.Entry)objectIterator2.next();
                    if (!Objects.equals(entry2.getValue(), "white")) {
                        addBanners(map, 15 - entry2.getIntKey(), (String)entry2.getValue());
                    }
                }
                return;
            });
            AIR = ExtraDataFixUtils.blockState("minecraft:air");
            MappingConstants.FIX.set(2);
            MappingConstants.FIX.set(3);
            MappingConstants.FIX.set(110);
            MappingConstants.FIX.set(140);
            MappingConstants.FIX.set(144);
            MappingConstants.FIX.set(25);
            MappingConstants.FIX.set(86);
            MappingConstants.FIX.set(26);
            MappingConstants.FIX.set(176);
            MappingConstants.FIX.set(177);
            MappingConstants.FIX.set(175);
            MappingConstants.FIX.set(64);
            MappingConstants.FIX.set(71);
            MappingConstants.FIX.set(193);
            MappingConstants.FIX.set(194);
            MappingConstants.FIX.set(195);
            MappingConstants.FIX.set(196);
            MappingConstants.FIX.set(197);
            MappingConstants.VIRTUAL.set(54);
            MappingConstants.VIRTUAL.set(146);
            MappingConstants.VIRTUAL.set(25);
            MappingConstants.VIRTUAL.set(26);
            MappingConstants.VIRTUAL.set(51);
            MappingConstants.VIRTUAL.set(53);
            MappingConstants.VIRTUAL.set(67);
            MappingConstants.VIRTUAL.set(108);
            MappingConstants.VIRTUAL.set(109);
            MappingConstants.VIRTUAL.set(114);
            MappingConstants.VIRTUAL.set(128);
            MappingConstants.VIRTUAL.set(134);
            MappingConstants.VIRTUAL.set(135);
            MappingConstants.VIRTUAL.set(136);
            MappingConstants.VIRTUAL.set(156);
            MappingConstants.VIRTUAL.set(163);
            MappingConstants.VIRTUAL.set(164);
            MappingConstants.VIRTUAL.set(180);
            MappingConstants.VIRTUAL.set(203);
            MappingConstants.VIRTUAL.set(55);
            MappingConstants.VIRTUAL.set(85);
            MappingConstants.VIRTUAL.set(113);
            MappingConstants.VIRTUAL.set(188);
            MappingConstants.VIRTUAL.set(189);
            MappingConstants.VIRTUAL.set(190);
            MappingConstants.VIRTUAL.set(191);
            MappingConstants.VIRTUAL.set(192);
            MappingConstants.VIRTUAL.set(93);
            MappingConstants.VIRTUAL.set(94);
            MappingConstants.VIRTUAL.set(101);
            MappingConstants.VIRTUAL.set(102);
            MappingConstants.VIRTUAL.set(160);
            MappingConstants.VIRTUAL.set(106);
            MappingConstants.VIRTUAL.set(107);
            MappingConstants.VIRTUAL.set(183);
            MappingConstants.VIRTUAL.set(184);
            MappingConstants.VIRTUAL.set(185);
            MappingConstants.VIRTUAL.set(186);
            MappingConstants.VIRTUAL.set(187);
            MappingConstants.VIRTUAL.set(132);
            MappingConstants.VIRTUAL.set(139);
            MappingConstants.VIRTUAL.set(199);
        }
    }
    
    static class Section
    {
        private final CrudeIncrementalIntIdentityHashBiMap<Dynamic<?>> palette;
        private final List<Dynamic<?>> listTag;
        private final Dynamic<?> section;
        private final boolean hasData;
        final Int2ObjectMap<IntList> toFix;
        final IntList update;
        public final int y;
        private final Set<Dynamic<?>> seen;
        private final int[] buffer;
        
        public Section(final Dynamic<?> section) {
            this.palette = CrudeIncrementalIntIdentityHashBiMap.create(32);
            this.toFix = new Int2ObjectLinkedOpenHashMap<IntList>();
            this.update = new IntArrayList();
            this.seen = Sets.newIdentityHashSet();
            this.buffer = new int[4096];
            this.listTag = (List<Dynamic<?>>)Lists.newArrayList();
            this.section = section;
            this.y = section.get("Y").asInt(0);
            this.hasData = section.get("Blocks").result().isPresent();
        }
        
        public Dynamic<?> getBlock(final int index) {
            if (index >= 0 && index <= 4095) {
                final Dynamic<?> dynamic = this.palette.byId(this.buffer[index]);
                return (dynamic == null) ? MappingConstants.AIR : dynamic;
            }
            return MappingConstants.AIR;
        }
        
        public void setBlock(final int index, final Dynamic<?> block) {
            if (this.seen.add(block)) {
                this.listTag.add("%%FILTER_ME%%".equals(ChunkPalettedStorageFix.getName(block)) ? MappingConstants.AIR : block);
            }
            this.buffer[index] = ChunkPalettedStorageFix.idFor(this.palette, block);
        }
        
        public int upgrade(int sides) {
            if (!this.hasData) {
                return sides;
            }
            final ByteBuffer byteBuffer = this.section.get("Blocks").asByteBufferOpt().result().get();
            final DataLayer dataLayer = this.section.get("Data").asByteBufferOpt().map(byteBuffer1 -> new DataLayer(DataFixUtils.toArray(byteBuffer1))).result().orElseGet(DataLayer::new);
            final DataLayer dataLayer2 = this.section.get("Add").asByteBufferOpt().map(byteBuffer1 -> new DataLayer(DataFixUtils.toArray(byteBuffer1))).result().orElseGet(DataLayer::new);
            this.seen.add(MappingConstants.AIR);
            ChunkPalettedStorageFix.idFor(this.palette, MappingConstants.AIR);
            this.listTag.add(MappingConstants.AIR);
            for (int i = 0; i < 4096; ++i) {
                final int i2 = i & 0xF;
                final int i3 = i >> 8 & 0xF;
                final int i4 = i >> 4 & 0xF;
                final int i5 = dataLayer2.get(i2, i3, i4) << 12 | (byteBuffer.get(i) & 0xFF) << 4 | dataLayer.get(i2, i3, i4);
                if (MappingConstants.FIX.get(i5 >> 4)) {
                    this.addFix(i5 >> 4, i);
                }
                if (MappingConstants.VIRTUAL.get(i5 >> 4)) {
                    final int sideMask = ChunkPalettedStorageFix.getSideMask(i2 == 0, i2 == 15, i4 == 0, i4 == 15);
                    if (sideMask == 0) {
                        this.update.add(i);
                    }
                    else {
                        sides |= sideMask;
                    }
                }
                this.setBlock(i, BlockStateData.getTag(i5));
            }
            return sides;
        }
        
        private void addFix(final int index, final int value) {
            IntList list = this.toFix.get(index);
            if (list == null) {
                list = new IntArrayList();
                this.toFix.put(index, list);
            }
            list.add(value);
        }
        
        public Dynamic<?> write() {
            Dynamic<?> dynamic = this.section;
            if (!this.hasData) {
                return dynamic;
            }
            dynamic = dynamic.set("Palette", dynamic.createList(this.listTag.stream()));
            final int max = Math.max(4, DataFixUtils.ceillog2(this.seen.size()));
            final PackedBitStorage packedBitStorage = new PackedBitStorage(max, 4096);
            for (int i = 0; i < this.buffer.length; ++i) {
                packedBitStorage.set(i, this.buffer[i]);
            }
            dynamic = dynamic.set("BlockStates", dynamic.createLongList(Arrays.stream(packedBitStorage.getRaw())));
            dynamic = dynamic.remove("Blocks");
            dynamic = dynamic.remove("Data");
            return dynamic.remove("Add");
        }
    }
    
    static final class UpgradeChunk
    {
        private int sides;
        private final Section[] sections;
        private final Dynamic<?> level;
        private final int x;
        private final int z;
        private final Int2ObjectMap<Dynamic<?>> blockEntities;
        
        public UpgradeChunk(final Dynamic<?> level) {
            this.sections = new Section[16];
            this.blockEntities = new Int2ObjectLinkedOpenHashMap<Dynamic<?>>(16);
            this.level = level;
            this.x = level.get("xPos").asInt(0) << 4;
            this.z = level.get("zPos").asInt(0) << 4;
            level.get("TileEntities").asStreamOpt().ifSuccess(stream -> stream.forEach(dynamic -> {
                final int i3 = dynamic.get("x").asInt(0) - this.x & 0xF;
                final int _int2 = dynamic.get("y").asInt(0);
                final int i4 = dynamic.get("z").asInt(0) - this.z & 0xF;
                final int i5 = _int2 << 8 | i4 << 4 | i3;
                if (this.blockEntities.put(i5, dynamic) != null) {
                    ChunkPalettedStorageFix.LOGGER.warn("In chunk: {}x{} found a duplicate block entity at position: [{}, {}, {}]", this.x, this.z, i3, _int2, i4);
                }
            }));
            final boolean _boolean = level.get("convertedFromAlphaFormat").asBoolean(false);
            level.get("Sections").asStreamOpt().ifSuccess(stream -> stream.forEach(dynamic -> {
                final Section section2 = new Section(dynamic);
                this.sides = section2.upgrade(this.sides);
                this.sections[section2.y] = section2;
            }));
            final Section[] sections = this.sections;
            for (int length = sections.length, j = 0; j < length; ++j) {
                final Section section = sections[j];
                if (section != null) {
                    for (Int2ObjectMap.Entry<IntList> entry : section.toFix.int2ObjectEntrySet()) {
                        final int i = section.y << 12;
                        switch (entry.getIntKey()) {
                            case 2: {
                                for (int i2 : entry.getValue()) {
                                    i2 |= i;
                                    final Dynamic<?> block = this.getBlock(i2);
                                    if ("minecraft:grass_block".equals(ChunkPalettedStorageFix.getName(block))) {
                                        final String name = ChunkPalettedStorageFix.getName(this.getBlock(relative(i2, Direction.UP)));
                                        if (!"minecraft:snow".equals(name) && !"minecraft:snow_layer".equals(name)) {
                                            continue;
                                        }
                                        this.setBlock(i2, MappingConstants.SNOWY_GRASS);
                                    }
                                }
                                continue;
                            }
                            case 3: {
                                for (int i1xxxxxxxxx : entry.getValue()) {
                                    i1xxxxxxxxx |= i;
                                    final Dynamic<?> block = this.getBlock(i1xxxxxxxxx);
                                    if ("minecraft:podzol".equals(ChunkPalettedStorageFix.getName(block))) {
                                        final String name = ChunkPalettedStorageFix.getName(this.getBlock(relative(i1xxxxxxxxx, Direction.UP)));
                                        if (!"minecraft:snow".equals(name) && !"minecraft:snow_layer".equals(name)) {
                                            continue;
                                        }
                                        this.setBlock(i1xxxxxxxxx, MappingConstants.SNOWY_PODZOL);
                                    }
                                }
                                continue;
                            }
                            case 25: {
                                for (int i1xxxxx : entry.getValue()) {
                                    i1xxxxx |= i;
                                    final Dynamic<?> block = this.removeBlockEntity(i1xxxxx);
                                    if (block != null) {
                                        final String name = Boolean.toString(block.get("powered").asBoolean(false)) + (byte)Math.min(Math.max(block.get("note").asInt(0), 0), 24);
                                        this.setBlock(i1xxxxx, MappingConstants.NOTE_BLOCK_MAP.getOrDefault(name, MappingConstants.NOTE_BLOCK_MAP.get("false0")));
                                    }
                                }
                                continue;
                            }
                            case 26: {
                                for (int i1xxxx : entry.getValue()) {
                                    i1xxxx |= i;
                                    final Dynamic<?> block = this.getBlockEntity(i1xxxx);
                                    final Dynamic<?> block2 = this.getBlock(i1xxxx);
                                    if (block != null) {
                                        final int _int = block.get("color").asInt(0);
                                        if (_int == 14 || _int < 0 || _int >= 16) {
                                            continue;
                                        }
                                        final String string = ChunkPalettedStorageFix.getProperty(block2, "facing") + ChunkPalettedStorageFix.getProperty(block2, "occupied") + ChunkPalettedStorageFix.getProperty(block2, "part") + _int;
                                        if (!MappingConstants.BED_BLOCK_MAP.containsKey(string)) {
                                            continue;
                                        }
                                        this.setBlock(i1xxxx, MappingConstants.BED_BLOCK_MAP.get(string));
                                    }
                                }
                                continue;
                            }
                            case 64:
                            case 71:
                            case 193:
                            case 194:
                            case 195:
                            case 196:
                            case 197: {
                                for (int i1xxx : entry.getValue()) {
                                    i1xxx |= i;
                                    final Dynamic<?> block = this.getBlock(i1xxx);
                                    if (ChunkPalettedStorageFix.getName(block).endsWith("_door")) {
                                        final Dynamic<?> block2 = this.getBlock(i1xxx);
                                        if (!"lower".equals(ChunkPalettedStorageFix.getProperty(block2, "half"))) {
                                            continue;
                                        }
                                        final int _int = relative(i1xxx, Direction.UP);
                                        final Dynamic<?> block3 = this.getBlock(_int);
                                        final String name2 = ChunkPalettedStorageFix.getName(block2);
                                        if (!name2.equals(ChunkPalettedStorageFix.getName(block3))) {
                                            continue;
                                        }
                                        final String property1 = ChunkPalettedStorageFix.getProperty(block2, "facing");
                                        final String property2 = ChunkPalettedStorageFix.getProperty(block2, "open");
                                        final String string2 = _boolean ? "left" : ChunkPalettedStorageFix.getProperty(block3, "hinge");
                                        final String string3 = _boolean ? "false" : ChunkPalettedStorageFix.getProperty(block3, "powered");
                                        this.setBlock(i1xxx, MappingConstants.DOOR_MAP.get(name2 + property1 + "lower" + string2 + property2 + string3));
                                        this.setBlock(_int, MappingConstants.DOOR_MAP.get(name2 + property1 + "upper" + string2 + property2 + string3));
                                    }
                                }
                                continue;
                            }
                            case 86: {
                                for (int i1xxxxxxxx : entry.getValue()) {
                                    i1xxxxxxxx |= i;
                                    final Dynamic<?> block = this.getBlock(i1xxxxxxxx);
                                    if ("minecraft:carved_pumpkin".equals(ChunkPalettedStorageFix.getName(block))) {
                                        final String name = ChunkPalettedStorageFix.getName(this.getBlock(relative(i1xxxxxxxx, Direction.DOWN)));
                                        if (!"minecraft:grass_block".equals(name) && !"minecraft:dirt".equals(name)) {
                                            continue;
                                        }
                                        this.setBlock(i1xxxxxxxx, MappingConstants.PUMPKIN);
                                    }
                                }
                                continue;
                            }
                            case 110: {
                                for (int i1xxxxxxx : entry.getValue()) {
                                    i1xxxxxxx |= i;
                                    final Dynamic<?> block = this.getBlock(i1xxxxxxx);
                                    if ("minecraft:mycelium".equals(ChunkPalettedStorageFix.getName(block))) {
                                        final String name = ChunkPalettedStorageFix.getName(this.getBlock(relative(i1xxxxxxx, Direction.UP)));
                                        if (!"minecraft:snow".equals(name) && !"minecraft:snow_layer".equals(name)) {
                                            continue;
                                        }
                                        this.setBlock(i1xxxxxxx, MappingConstants.SNOWY_MYCELIUM);
                                    }
                                }
                                continue;
                            }
                            case 140: {
                                for (int i1xx : entry.getValue()) {
                                    i1xx |= i;
                                    final Dynamic<?> block = this.removeBlockEntity(i1xx);
                                    if (block != null) {
                                        final String name = block.get("Item").asString("") + block.get("Data").asInt(0);
                                        this.setBlock(i1xx, MappingConstants.FLOWER_POT_MAP.getOrDefault(name, MappingConstants.FLOWER_POT_MAP.get("minecraft:air0")));
                                    }
                                }
                                continue;
                            }
                            case 144: {
                                for (int i1xxxxxx : entry.getValue()) {
                                    i1xxxxxx |= i;
                                    final Dynamic<?> block = this.getBlockEntity(i1xxxxxx);
                                    if (block != null) {
                                        final String name = String.valueOf(block.get("SkullType").asInt(0));
                                        final String property3 = ChunkPalettedStorageFix.getProperty(this.getBlock(i1xxxxxx), "facing");
                                        String string;
                                        if (!"up".equals(property3) && !"down".equals(property3)) {
                                            string = name + property3;
                                        }
                                        else {
                                            string = name + block.get("Rot").asInt(0);
                                        }
                                        block.remove("SkullType");
                                        block.remove("facing");
                                        block.remove("Rot");
                                        this.setBlock(i1xxxxxx, MappingConstants.SKULL_MAP.getOrDefault(string, MappingConstants.SKULL_MAP.get("0north")));
                                    }
                                }
                                continue;
                            }
                            case 175: {
                                for (int i1x : entry.getValue()) {
                                    i1x |= i;
                                    final Dynamic<?> block = this.getBlock(i1x);
                                    if ("upper".equals(ChunkPalettedStorageFix.getProperty(block, "half"))) {
                                        final Dynamic<?> block2 = this.getBlock(relative(i1x, Direction.DOWN));
                                        final String name3;
                                        final String property3 = name3 = ChunkPalettedStorageFix.getName(block2);
                                        switch (name3) {
                                            case "minecraft:sunflower": {
                                                this.setBlock(i1x, MappingConstants.UPPER_SUNFLOWER);
                                                continue;
                                            }
                                            case "minecraft:lilac": {
                                                this.setBlock(i1x, MappingConstants.UPPER_LILAC);
                                                continue;
                                            }
                                            case "minecraft:tall_grass": {
                                                this.setBlock(i1x, MappingConstants.UPPER_TALL_GRASS);
                                                continue;
                                            }
                                            case "minecraft:large_fern": {
                                                this.setBlock(i1x, MappingConstants.UPPER_LARGE_FERN);
                                                continue;
                                            }
                                            case "minecraft:rose_bush": {
                                                this.setBlock(i1x, MappingConstants.UPPER_ROSE_BUSH);
                                                continue;
                                            }
                                            case "minecraft:peony": {
                                                this.setBlock(i1x, MappingConstants.UPPER_PEONY);
                                                continue;
                                            }
                                        }
                                    }
                                }
                                continue;
                            }
                            case 176:
                            case 177: {
                                for (int i1xxxxxxxxxx : entry.getValue()) {
                                    i1xxxxxxxxxx |= i;
                                    final Dynamic<?> block = this.getBlockEntity(i1xxxxxxxxxx);
                                    final Dynamic<?> block2 = this.getBlock(i1xxxxxxxxxx);
                                    if (block != null) {
                                        final int _int = block.get("Base").asInt(0);
                                        if (_int == 15 || _int < 0 || _int >= 16) {
                                            continue;
                                        }
                                        final String string = ChunkPalettedStorageFix.getProperty(block2, (entry.getIntKey() == 176) ? "rotation" : "facing") + "_" + _int;
                                        if (!MappingConstants.BANNER_BLOCK_MAP.containsKey(string)) {
                                            continue;
                                        }
                                        this.setBlock(i1xxxxxxxxxx, MappingConstants.BANNER_BLOCK_MAP.get(string));
                                    }
                                }
                                continue;
                            }
                        }
                    }
                }
            }
        }
        
        private Dynamic<?> getBlockEntity(final int index) {
            return this.blockEntities.get(index);
        }
        
        private Dynamic<?> removeBlockEntity(final int index) {
            return this.blockEntities.remove(index);
        }
        
        public static int relative(final int data, final Direction direction) {
            return switch (direction.getAxis().ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> {
                    final int i = (data & 0xF) + direction.getAxisDirection().getStep();
                    yield (i >= 0 && i <= 15) ? ((data & 0xFFFFFFF0) | i) : -1;
                }
                case 1 -> {
                    final int i = (data >> 8) + direction.getAxisDirection().getStep();
                    yield (i >= 0 && i <= 255) ? ((data & 0xFF) | i << 8) : -1;
                }
                case 2 -> {
                    final int i = (data >> 4 & 0xF) + direction.getAxisDirection().getStep();
                    yield (i >= 0 && i <= 15) ? ((data & 0xFFFFFF0F) | i << 4) : -1;
                }
            };
        }
        
        private void setBlock(final int index, final Dynamic<?> block) {
            if (index >= 0 && index <= 65535) {
                final Section section = this.getSection(index);
                if (section != null) {
                    section.setBlock(index & 0xFFF, block);
                }
            }
        }
        
        private Section getSection(final int index) {
            final int i = index >> 12;
            return (i < this.sections.length) ? this.sections[i] : null;
        }
        
        public Dynamic<?> getBlock(final int index) {
            if (index >= 0 && index <= 65535) {
                final Section section = this.getSection(index);
                return (section == null) ? MappingConstants.AIR : section.getBlock(index & 0xFFF);
            }
            return MappingConstants.AIR;
        }
        
        public Dynamic<?> write() {
            Dynamic<?> dynamic = this.level;
            if (this.blockEntities.isEmpty()) {
                dynamic = dynamic.remove("TileEntities");
            }
            else {
                dynamic = dynamic.set("TileEntities", dynamic.createList(this.blockEntities.values().stream()));
            }
            Dynamic<?> dynamic2 = dynamic.emptyMap();
            final List<Dynamic<?>> list = (List<Dynamic<?>>)Lists.newArrayList();
            for (final Section section : this.sections) {
                if (section != null) {
                    list.add(section.write());
                    dynamic2 = dynamic2.set(String.valueOf(section.y), dynamic2.createIntList(Arrays.stream(section.update.toIntArray())));
                }
            }
            Dynamic<?> dynamic3 = dynamic.emptyMap();
            dynamic3 = dynamic3.set("Sides", dynamic3.createByte((byte)this.sides));
            dynamic3 = dynamic3.set("Indices", dynamic2);
            return dynamic.set("UpgradeData", dynamic3).set("Sections", dynamic3.createList(list.stream()));
        }
    }
}
