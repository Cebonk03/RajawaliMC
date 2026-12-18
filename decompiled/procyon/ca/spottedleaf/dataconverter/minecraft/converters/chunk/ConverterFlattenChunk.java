// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.converters.chunk;

import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.util.datafix.PackedBitStorage;
import com.mojang.datafixers.DataFixUtils;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import java.util.Arrays;
import java.util.function.Consumer;
import ca.spottedleaf.dataconverter.types.Types;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.Iterator;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.HelperItemNameV102;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.HashMap;
import com.mojang.logging.LogUtils;
import ca.spottedleaf.dataconverter.types.ObjectType;
import java.util.Objects;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.HelperBlockFlatteningV1450;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Map;
import java.util.BitSet;
import org.slf4j.Logger;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class ConverterFlattenChunk extends DataConverter<MapType, MapType>
{
    private static final Logger LOGGER;
    static final BitSet VIRTUAL_SET;
    static final BitSet IDS_NEEDING_FIX_SET;
    static final boolean[] VIRTUAL;
    static final boolean[] IDS_NEEDING_FIX;
    static final MapType PUMPKIN;
    static final MapType SNOWY_PODZOL;
    static final MapType SNOWY_GRASS;
    static final MapType SNOWY_MYCELIUM;
    static final MapType UPPER_SUNFLOWER;
    static final MapType UPPER_LILAC;
    static final MapType UPPER_TALL_GRASS;
    static final MapType UPPER_LARGE_FERN;
    static final MapType UPPER_ROSE_BUSH;
    static final MapType UPPER_PEONY;
    static final Map<String, MapType> FLOWER_POT_MAP;
    static final Map<String, MapType> SKULL_MAP;
    static final Map<String, MapType> DOOR_MAP;
    static final Map<String, MapType> NOTE_BLOCK_MAP;
    static final Int2ObjectOpenHashMap<String> DYE_COLOR_MAP;
    static final Map<String, MapType> BED_BLOCK_MAP;
    static final Map<String, MapType> BANNER_BLOCK_MAP;
    static final MapType AIR;
    
    private static boolean[] toBooleanArray(final BitSet set) {
        final boolean[] ret = new boolean[4096];
        for (int i = 0; i < 4096; ++i) {
            ret[i] = set.get(i);
        }
        return ret;
    }
    
    private static void mapSkull(final Map<String, MapType> into, final int oldId, final String newId, final String skullType) {
        into.put(oldId + "north", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + newId + "_wall_" + skullType + "',Properties:{facing:'north'}}"));
        into.put(oldId + "east", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + newId + "_wall_" + skullType + "',Properties:{facing:'east'}}"));
        into.put(oldId + "south", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + newId + "_wall_" + skullType + "',Properties:{facing:'south'}}"));
        into.put(oldId + "west", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + newId + "_wall_" + skullType + "',Properties:{facing:'west'}}"));
        for (int rotation = 0; rotation < 16; ++rotation) {
            into.put("" + oldId + rotation, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + newId + "_" + skullType + "',Properties:{rotation:'" + rotation + "'}}"));
        }
    }
    
    private static void mapDoor(final Map<String, MapType> into, final String type, final int oldId) {
        into.put("minecraft:" + type + "eastlowerleftfalsefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'false',powered:'false'}}"));
        into.put("minecraft:" + type + "eastlowerleftfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "eastlowerlefttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "eastlowerlefttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'east',half:'lower',hinge:'left',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "eastlowerrightfalsefalse", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId)));
        into.put("minecraft:" + type + "eastlowerrightfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'east',half:'lower',hinge:'right',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "eastlowerrighttruefalse", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 4)));
        into.put("minecraft:" + type + "eastlowerrighttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'east',half:'lower',hinge:'right',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "eastupperleftfalsefalse", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 8)));
        into.put("minecraft:" + type + "eastupperleftfalsetrue", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 10)));
        into.put("minecraft:" + type + "eastupperlefttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'east',half:'upper',hinge:'left',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "eastupperlefttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'east',half:'upper',hinge:'left',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "eastupperrightfalsefalse", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 9)));
        into.put("minecraft:" + type + "eastupperrightfalsetrue", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 11)));
        into.put("minecraft:" + type + "eastupperrighttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'east',half:'upper',hinge:'right',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "eastupperrighttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'east',half:'upper',hinge:'right',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "northlowerleftfalsefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'false',powered:'false'}}"));
        into.put("minecraft:" + type + "northlowerleftfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "northlowerlefttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "northlowerlefttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'lower',hinge:'left',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "northlowerrightfalsefalse", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 3)));
        into.put("minecraft:" + type + "northlowerrightfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'lower',hinge:'right',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "northlowerrighttruefalse", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 7)));
        into.put("minecraft:" + type + "northlowerrighttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'lower',hinge:'right',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "northupperleftfalsefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'false',powered:'false'}}"));
        into.put("minecraft:" + type + "northupperleftfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "northupperlefttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "northupperlefttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'upper',hinge:'left',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "northupperrightfalsefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'false',powered:'false'}}"));
        into.put("minecraft:" + type + "northupperrightfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "northupperrighttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "northupperrighttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'north',half:'upper',hinge:'right',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "southlowerleftfalsefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'false',powered:'false'}}"));
        into.put("minecraft:" + type + "southlowerleftfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "southlowerlefttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "southlowerlefttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'lower',hinge:'left',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "southlowerrightfalsefalse", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 1)));
        into.put("minecraft:" + type + "southlowerrightfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'lower',hinge:'right',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "southlowerrighttruefalse", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 5)));
        into.put("minecraft:" + type + "southlowerrighttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'lower',hinge:'right',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "southupperleftfalsefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'false',powered:'false'}}"));
        into.put("minecraft:" + type + "southupperleftfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "southupperlefttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "southupperlefttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'upper',hinge:'left',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "southupperrightfalsefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'false',powered:'false'}}"));
        into.put("minecraft:" + type + "southupperrightfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "southupperrighttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "southupperrighttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'south',half:'upper',hinge:'right',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "westlowerleftfalsefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'false',powered:'false'}}"));
        into.put("minecraft:" + type + "westlowerleftfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "westlowerlefttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "westlowerlefttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'lower',hinge:'left',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "westlowerrightfalsefalse", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 2)));
        into.put("minecraft:" + type + "westlowerrightfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'lower',hinge:'right',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "westlowerrighttruefalse", (MapType)Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(oldId + 6)));
        into.put("minecraft:" + type + "westlowerrighttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'lower',hinge:'right',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "westupperleftfalsefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'false',powered:'false'}}"));
        into.put("minecraft:" + type + "westupperleftfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "westupperlefttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "westupperlefttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'upper',hinge:'left',open:'true',powered:'true'}}"));
        into.put("minecraft:" + type + "westupperrightfalsefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'false',powered:'false'}}"));
        into.put("minecraft:" + type + "westupperrightfalsetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'false',powered:'true'}}"));
        into.put("minecraft:" + type + "westupperrighttruefalse", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'true',powered:'false'}}"));
        into.put("minecraft:" + type + "westupperrighttruetrue", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + type + "',Properties:{facing:'west',half:'upper',hinge:'right',open:'true',powered:'true'}}"));
    }
    
    private static void addBeds(final Map<String, MapType> into, final int colourId, final String colourName) {
        into.put("southfalsefoot" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'south',occupied:'false',part:'foot'}}"));
        into.put("westfalsefoot" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'west',occupied:'false',part:'foot'}}"));
        into.put("northfalsefoot" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'north',occupied:'false',part:'foot'}}"));
        into.put("eastfalsefoot" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'east',occupied:'false',part:'foot'}}"));
        into.put("southfalsehead" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'south',occupied:'false',part:'head'}}"));
        into.put("westfalsehead" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'west',occupied:'false',part:'head'}}"));
        into.put("northfalsehead" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'north',occupied:'false',part:'head'}}"));
        into.put("eastfalsehead" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'east',occupied:'false',part:'head'}}"));
        into.put("southtruehead" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'south',occupied:'true',part:'head'}}"));
        into.put("westtruehead" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'west',occupied:'true',part:'head'}}"));
        into.put("northtruehead" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'north',occupied:'true',part:'head'}}"));
        into.put("easttruehead" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_bed',Properties:{facing:'east',occupied:'true',part:'head'}}"));
    }
    
    private static void addBanners(final Map<String, MapType> into, final int colourId, final String colourName) {
        for (int rotation = 0; rotation < 16; ++rotation) {
            into.put(rotation + "_" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_banner',Properties:{rotation:'" + rotation + "'}}"));
        }
        into.put("north_" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_wall_banner',Properties:{facing:'north'}}"));
        into.put("south_" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_wall_banner',Properties:{facing:'south'}}"));
        into.put("west_" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_wall_banner',Properties:{facing:'west'}}"));
        into.put("east_" + colourId, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:" + colourName + "_wall_banner',Properties:{facing:'east'}}"));
    }
    
    public ConverterFlattenChunk() {
        super(1451, 1);
    }
    
    static String getName(final MapType blockState) {
        return blockState.getString("Name");
    }
    
    static String getProperty(final MapType blockState, final String propertyName) {
        final MapType properties = blockState.getMap("Properties");
        if (properties == null) {
            return "";
        }
        return properties.getString(propertyName, "");
    }
    
    static int getSideMask(final boolean noLeft, final boolean noRight, final boolean noBack, final boolean noForward) {
        if (noBack) {
            if (noRight) {
                return 2;
            }
            if (noLeft) {
                return 128;
            }
            return 1;
        }
        else if (noForward) {
            if (noLeft) {
                return 32;
            }
            if (noRight) {
                return 8;
            }
            return 16;
        }
        else {
            if (noRight) {
                return 4;
            }
            if (noLeft) {
                return 64;
            }
            return 0;
        }
    }
    
    @Override
    public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
        final MapType level = data.getMap("Level");
        if (level == null) {
            return null;
        }
        if (!level.hasKey("Sections", ObjectType.LIST)) {
            return null;
        }
        data.setMap("Level", new UpgradeChunk(level).writeBackToLevel());
        return null;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        VIRTUAL_SET = new BitSet(256);
        (IDS_NEEDING_FIX_SET = new BitSet(256)).set(2);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(3);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(110);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(140);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(144);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(25);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(86);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(26);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(176);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(177);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(175);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(64);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(71);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(193);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(194);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(195);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(196);
        ConverterFlattenChunk.IDS_NEEDING_FIX_SET.set(197);
        ConverterFlattenChunk.VIRTUAL_SET.set(54);
        ConverterFlattenChunk.VIRTUAL_SET.set(146);
        ConverterFlattenChunk.VIRTUAL_SET.set(25);
        ConverterFlattenChunk.VIRTUAL_SET.set(26);
        ConverterFlattenChunk.VIRTUAL_SET.set(51);
        ConverterFlattenChunk.VIRTUAL_SET.set(53);
        ConverterFlattenChunk.VIRTUAL_SET.set(67);
        ConverterFlattenChunk.VIRTUAL_SET.set(108);
        ConverterFlattenChunk.VIRTUAL_SET.set(109);
        ConverterFlattenChunk.VIRTUAL_SET.set(114);
        ConverterFlattenChunk.VIRTUAL_SET.set(128);
        ConverterFlattenChunk.VIRTUAL_SET.set(134);
        ConverterFlattenChunk.VIRTUAL_SET.set(135);
        ConverterFlattenChunk.VIRTUAL_SET.set(136);
        ConverterFlattenChunk.VIRTUAL_SET.set(156);
        ConverterFlattenChunk.VIRTUAL_SET.set(163);
        ConverterFlattenChunk.VIRTUAL_SET.set(164);
        ConverterFlattenChunk.VIRTUAL_SET.set(180);
        ConverterFlattenChunk.VIRTUAL_SET.set(203);
        ConverterFlattenChunk.VIRTUAL_SET.set(55);
        ConverterFlattenChunk.VIRTUAL_SET.set(85);
        ConverterFlattenChunk.VIRTUAL_SET.set(113);
        ConverterFlattenChunk.VIRTUAL_SET.set(188);
        ConverterFlattenChunk.VIRTUAL_SET.set(189);
        ConverterFlattenChunk.VIRTUAL_SET.set(190);
        ConverterFlattenChunk.VIRTUAL_SET.set(191);
        ConverterFlattenChunk.VIRTUAL_SET.set(192);
        ConverterFlattenChunk.VIRTUAL_SET.set(93);
        ConverterFlattenChunk.VIRTUAL_SET.set(94);
        ConverterFlattenChunk.VIRTUAL_SET.set(101);
        ConverterFlattenChunk.VIRTUAL_SET.set(102);
        ConverterFlattenChunk.VIRTUAL_SET.set(160);
        ConverterFlattenChunk.VIRTUAL_SET.set(106);
        ConverterFlattenChunk.VIRTUAL_SET.set(107);
        ConverterFlattenChunk.VIRTUAL_SET.set(183);
        ConverterFlattenChunk.VIRTUAL_SET.set(184);
        ConverterFlattenChunk.VIRTUAL_SET.set(185);
        ConverterFlattenChunk.VIRTUAL_SET.set(186);
        ConverterFlattenChunk.VIRTUAL_SET.set(187);
        ConverterFlattenChunk.VIRTUAL_SET.set(132);
        ConverterFlattenChunk.VIRTUAL_SET.set(139);
        ConverterFlattenChunk.VIRTUAL_SET.set(199);
        VIRTUAL = toBooleanArray(ConverterFlattenChunk.VIRTUAL_SET);
        IDS_NEEDING_FIX = toBooleanArray(ConverterFlattenChunk.IDS_NEEDING_FIX_SET);
        PUMPKIN = HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:pumpkin'}");
        SNOWY_PODZOL = HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:podzol',Properties:{snowy:'true'}}");
        SNOWY_GRASS = HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:grass_block',Properties:{snowy:'true'}}");
        SNOWY_MYCELIUM = HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:mycelium',Properties:{snowy:'true'}}");
        UPPER_SUNFLOWER = HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:sunflower',Properties:{half:'upper'}}");
        UPPER_LILAC = HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:lilac',Properties:{half:'upper'}}");
        UPPER_TALL_GRASS = HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:tall_grass',Properties:{half:'upper'}}");
        UPPER_LARGE_FERN = HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:large_fern',Properties:{half:'upper'}}");
        UPPER_ROSE_BUSH = HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:rose_bush',Properties:{half:'upper'}}");
        UPPER_PEONY = HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:peony',Properties:{half:'upper'}}");
        (FLOWER_POT_MAP = new HashMap<String, MapType>()).put("minecraft:air0", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:flower_pot'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:red_flower0", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_poppy'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:red_flower1", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_blue_orchid'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:red_flower2", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_allium'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:red_flower3", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_azure_bluet'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:red_flower4", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_red_tulip'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:red_flower5", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_orange_tulip'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:red_flower6", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_white_tulip'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:red_flower7", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_pink_tulip'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:red_flower8", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_oxeye_daisy'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:yellow_flower0", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_dandelion'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:sapling0", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_oak_sapling'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:sapling1", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_spruce_sapling'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:sapling2", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_birch_sapling'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:sapling3", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_jungle_sapling'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:sapling4", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_acacia_sapling'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:sapling5", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_dark_oak_sapling'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:red_mushroom0", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_red_mushroom'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:brown_mushroom0", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_brown_mushroom'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:deadbush0", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_dead_bush'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:tallgrass2", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_fern'}"));
        ConverterFlattenChunk.FLOWER_POT_MAP.put("minecraft:cactus0", HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:potted_cactus'}"));
        mapSkull(SKULL_MAP = new HashMap<String, MapType>(), 0, "skeleton", "skull");
        mapSkull(ConverterFlattenChunk.SKULL_MAP, 1, "wither_skeleton", "skull");
        mapSkull(ConverterFlattenChunk.SKULL_MAP, 2, "zombie", "head");
        mapSkull(ConverterFlattenChunk.SKULL_MAP, 3, "player", "head");
        mapSkull(ConverterFlattenChunk.SKULL_MAP, 4, "creeper", "head");
        mapSkull(ConverterFlattenChunk.SKULL_MAP, 5, "dragon", "head");
        mapDoor(DOOR_MAP = new HashMap<String, MapType>(), "oak_door", 1024);
        mapDoor(ConverterFlattenChunk.DOOR_MAP, "iron_door", 1136);
        mapDoor(ConverterFlattenChunk.DOOR_MAP, "spruce_door", 3088);
        mapDoor(ConverterFlattenChunk.DOOR_MAP, "birch_door", 3104);
        mapDoor(ConverterFlattenChunk.DOOR_MAP, "jungle_door", 3120);
        mapDoor(ConverterFlattenChunk.DOOR_MAP, "acacia_door", 3136);
        mapDoor(ConverterFlattenChunk.DOOR_MAP, "dark_oak_door", 3152);
        NOTE_BLOCK_MAP = new HashMap<String, MapType>();
        for (int note = 0; note < 26; ++note) {
            ConverterFlattenChunk.NOTE_BLOCK_MAP.put("true" + note, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:note_block',Properties:{powered:'true',note:'" + note + "'}}"));
            ConverterFlattenChunk.NOTE_BLOCK_MAP.put("false" + note, HelperBlockFlatteningV1450.parseTag("{Name:'minecraft:note_block',Properties:{powered:'false',note:'" + note + "'}}"));
        }
        (DYE_COLOR_MAP = new Int2ObjectOpenHashMap<String>()).put(0, "white");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(1, "orange");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(2, "magenta");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(3, "light_blue");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(4, "yellow");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(5, "lime");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(6, "pink");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(7, "gray");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(8, "light_gray");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(9, "cyan");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(10, "purple");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(11, "blue");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(12, "brown");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(13, "green");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(14, "red");
        ConverterFlattenChunk.DYE_COLOR_MAP.put(15, "black");
        BED_BLOCK_MAP = new HashMap<String, MapType>();
        for (final Int2ObjectMap.Entry<String> entry : ConverterFlattenChunk.DYE_COLOR_MAP.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "red")) {
                addBeds(ConverterFlattenChunk.BED_BLOCK_MAP, entry.getIntKey(), entry.getValue());
            }
        }
        BANNER_BLOCK_MAP = new HashMap<String, MapType>();
        for (final Int2ObjectMap.Entry<String> entry : ConverterFlattenChunk.DYE_COLOR_MAP.int2ObjectEntrySet()) {
            if (!Objects.equals(entry.getValue(), "white")) {
                addBanners(ConverterFlattenChunk.BANNER_BLOCK_MAP, 15 - entry.getIntKey(), entry.getValue());
            }
        }
        AIR = Objects.requireNonNull(HelperBlockFlatteningV1450.getNBTForId(0));
    }
    
    enum Direction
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
        
        public enum Axis
        {
            X, 
            Y, 
            Z;
        }
    }
    
    static class DataLayer
    {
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
        
        public static DataLayer getOrNull(final byte[] data) {
            return (data == null) ? null : new DataLayer(data);
        }
        
        public static DataLayer getOrCreate(final byte[] data) {
            return (data == null) ? new DataLayer() : new DataLayer(data);
        }
        
        public int get(final int index) {
            final byte value = this.data[index >>> 1];
            return value >>> ((index & 0x1) << 2) & 0xF;
        }
        
        public int get(final int x, final int y, final int z) {
            final int index = y << 8 | z << 4 | x;
            final byte value = this.data[index >>> 1];
            return value >>> ((index & 0x1) << 2) & 0xF;
        }
    }
    
    static final class UpgradeChunk
    {
        int sides;
        final Section[] sections;
        final MapType level;
        final int blockX;
        final int blockZ;
        final Int2ObjectLinkedOpenHashMap<MapType> tileEntities;
        
        public UpgradeChunk(final MapType level) {
            this.sections = new Section[16];
            this.tileEntities = new Int2ObjectLinkedOpenHashMap<MapType>(16);
            this.level = level;
            this.blockX = level.getInt("xPos") << 4;
            this.blockZ = level.getInt("zPos") << 4;
            final ListType tileEntities = level.getList("TileEntities", ObjectType.MAP);
            if (tileEntities != null) {
                for (int i = 0, len = tileEntities.size(); i < len; ++i) {
                    final MapType tileEntity = tileEntities.getMap(i);
                    final int x = tileEntity.getInt("x") - this.blockX & 0xF;
                    final int y = tileEntity.getInt("y");
                    final int z = tileEntity.getInt("z") - this.blockZ & 0xF;
                    final int index = y << 8 | z << 4 | x;
                    if (this.tileEntities.put(index, tileEntity) != null) {
                        ConverterFlattenChunk.LOGGER.warn("In chunk: {}x{} found a duplicate block entity at position (ConverterFlattenChunk): [{}, {}, {}]", this.blockX, this.blockZ, x, y, z);
                    }
                }
            }
            final boolean convertedFromAlphaFormat = level.getBoolean("convertedFromAlphaFormat");
            final ListType sections = level.getList("Sections", ObjectType.MAP);
            if (sections != null) {
                for (int j = 0, len2 = sections.size(); j < len2; ++j) {
                    final MapType sectionData = sections.getMap(j);
                    final Section section = new Section(sectionData);
                    if (section.y < 0 || section.y > 15) {
                        ConverterFlattenChunk.LOGGER.warn("In chunk: {}x{} found an invalid chunk section y (ConverterFlattenChunk): {}", this.blockX, this.blockZ, section.y);
                    }
                    else {
                        if (this.sections[section.y] != null) {
                            ConverterFlattenChunk.LOGGER.warn("In chunk: {}x{} found a duplicate chunk section (ConverterFlattenChunk): {}", this.blockX, this.blockZ, section.y);
                        }
                        this.sides = section.upgrade(this.sides);
                        this.sections[section.y] = section;
                    }
                }
            }
            final Section[] sections2 = this.sections;
            for (int length = sections2.length, k = 0; k < length; ++k) {
                final Section section = sections2[k];
                if (section != null) {
                    final int yIndex = section.y << 12;
                    final Iterator<Int2ObjectMap.Entry<IntArrayList>> iterator = section.toFix.int2ObjectEntrySet().fastIterator();
                    while (iterator.hasNext()) {
                        final Int2ObjectMap.Entry<IntArrayList> fixEntry = iterator.next();
                        final IntIterator positionIterator = fixEntry.getValue().iterator();
                        switch (fixEntry.getIntKey()) {
                            case 2: {
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType blockState = this.getBlock(position);
                                    if (!"minecraft:grass_block".equals(ConverterFlattenChunk.getName(blockState))) {
                                        continue;
                                    }
                                    final String blockAbove = ConverterFlattenChunk.getName(this.getBlock(relative(position, Direction.UP)));
                                    if (!"minecraft:snow".equals(blockAbove) && !"minecraft:snow_layer".equals(blockAbove)) {
                                        continue;
                                    }
                                    this.setBlock(position, ConverterFlattenChunk.SNOWY_GRASS);
                                }
                                continue;
                            }
                            case 3: {
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType blockState = this.getBlock(position);
                                    if (!"minecraft:podzol".equals(ConverterFlattenChunk.getName(blockState))) {
                                        continue;
                                    }
                                    final String blockAbove = ConverterFlattenChunk.getName(this.getBlock(relative(position, Direction.UP)));
                                    if (!"minecraft:snow".equals(blockAbove) && !"minecraft:snow_layer".equals(blockAbove)) {
                                        continue;
                                    }
                                    this.setBlock(position, ConverterFlattenChunk.SNOWY_PODZOL);
                                }
                                continue;
                            }
                            case 25: {
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType tile = this.removeBlockEntity(position);
                                    if (tile != null) {
                                        final String state = Boolean.toString(tile.getBoolean("powered")) + (byte)Math.min(Math.max(tile.getInt("note"), 0), 24);
                                        this.setBlock(position, ConverterFlattenChunk.NOTE_BLOCK_MAP.getOrDefault(state, ConverterFlattenChunk.NOTE_BLOCK_MAP.get("false0")));
                                    }
                                }
                                continue;
                            }
                            case 26: {
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType tile = this.getBlockEntity(position);
                                    if (tile == null) {
                                        continue;
                                    }
                                    final MapType blockState2 = this.getBlock(position);
                                    final int colour = tile.getInt("color");
                                    if (colour == 14 || colour < 0 || colour >= 16) {
                                        continue;
                                    }
                                    final String state2 = ConverterFlattenChunk.getProperty(blockState2, "facing") + ConverterFlattenChunk.getProperty(blockState2, "occupied") + ConverterFlattenChunk.getProperty(blockState2, "part") + colour;
                                    final MapType update = ConverterFlattenChunk.BED_BLOCK_MAP.get(state2);
                                    if (update == null) {
                                        continue;
                                    }
                                    this.setBlock(position, update);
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
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType blockState = this.getBlock(position);
                                    if (!ConverterFlattenChunk.getName(blockState).endsWith("_door")) {
                                        continue;
                                    }
                                    if (!"lower".equals(ConverterFlattenChunk.getProperty(blockState, "half"))) {
                                        continue;
                                    }
                                    final int positionAbove = relative(position, Direction.UP);
                                    final MapType blockStateAbove = this.getBlock(positionAbove);
                                    final String name = ConverterFlattenChunk.getName(blockState);
                                    if (!name.equals(ConverterFlattenChunk.getName(blockStateAbove))) {
                                        continue;
                                    }
                                    final String facingBelow = ConverterFlattenChunk.getProperty(blockState, "facing");
                                    final String openBelow = ConverterFlattenChunk.getProperty(blockState, "open");
                                    final String hingeAbove = convertedFromAlphaFormat ? "left" : ConverterFlattenChunk.getProperty(blockStateAbove, "hinge");
                                    final String poweredAbove = convertedFromAlphaFormat ? "false" : ConverterFlattenChunk.getProperty(blockStateAbove, "powered");
                                    this.setBlock(position, ConverterFlattenChunk.DOOR_MAP.get(name + facingBelow + "lower" + hingeAbove + openBelow + poweredAbove));
                                    this.setBlock(positionAbove, ConverterFlattenChunk.DOOR_MAP.get(name + facingBelow + "upper" + hingeAbove + openBelow + poweredAbove));
                                }
                                continue;
                            }
                            case 86: {
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType blockState = this.getBlock(position);
                                    if ("minecraft:carved_pumpkin".equals(ConverterFlattenChunk.getName(blockState))) {
                                        final String downName = ConverterFlattenChunk.getName(this.getBlock(relative(position, Direction.DOWN)));
                                        if (!"minecraft:grass_block".equals(downName) && !"minecraft:dirt".equals(downName)) {
                                            continue;
                                        }
                                        this.setBlock(position, ConverterFlattenChunk.PUMPKIN);
                                    }
                                }
                                continue;
                            }
                            case 110: {
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType blockState = this.getBlock(position);
                                    if ("minecraft:mycelium".equals(ConverterFlattenChunk.getName(blockState))) {
                                        final String nameAbove = ConverterFlattenChunk.getName(this.getBlock(relative(position, Direction.UP)));
                                        if (!"minecraft:snow".equals(nameAbove) && !"minecraft:snow_layer".equals(nameAbove)) {
                                            continue;
                                        }
                                        this.setBlock(position, ConverterFlattenChunk.SNOWY_MYCELIUM);
                                    }
                                }
                                continue;
                            }
                            case 140: {
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType tile = this.removeBlockEntity(position);
                                    if (tile == null) {
                                        continue;
                                    }
                                    String item;
                                    if (tile.hasKey("Item", ObjectType.NUMBER)) {
                                        item = HelperItemNameV102.getNameFromId(tile.getInt("Item"));
                                    }
                                    else {
                                        item = tile.getString("Item", "");
                                    }
                                    final String state3 = item + tile.getInt("Data");
                                    this.setBlock(position, ConverterFlattenChunk.FLOWER_POT_MAP.getOrDefault(state3, ConverterFlattenChunk.FLOWER_POT_MAP.get("minecraft:air0")));
                                }
                                continue;
                            }
                            case 144: {
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType tile = this.getBlockEntity(position);
                                    if (tile == null) {
                                        continue;
                                    }
                                    final String typeString = Integer.toString(tile.getInt("SkullType"));
                                    final String facing = ConverterFlattenChunk.getProperty(this.getBlock(position), "facing");
                                    String state2;
                                    if (!"up".equals(facing) && !"down".equals(facing)) {
                                        state2 = typeString + facing;
                                    }
                                    else {
                                        state2 = typeString + tile.getInt("Rot");
                                    }
                                    tile.remove("SkullType");
                                    tile.remove("facing");
                                    tile.remove("Rot");
                                    this.setBlock(position, ConverterFlattenChunk.SKULL_MAP.getOrDefault(state2, ConverterFlattenChunk.SKULL_MAP.get("0north")));
                                }
                                continue;
                            }
                            case 175: {
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType blockState = this.getBlock(position);
                                    if (!"upper".equals(ConverterFlattenChunk.getProperty(blockState, "half"))) {
                                        continue;
                                    }
                                    final MapType blockStateBelow = this.getBlock(relative(position, Direction.DOWN));
                                    final String name2;
                                    final String nameBelow = name2 = ConverterFlattenChunk.getName(blockStateBelow);
                                    switch (name2) {
                                        case "minecraft:sunflower": {
                                            this.setBlock(position, ConverterFlattenChunk.UPPER_SUNFLOWER);
                                            continue;
                                        }
                                        case "minecraft:lilac": {
                                            this.setBlock(position, ConverterFlattenChunk.UPPER_LILAC);
                                            continue;
                                        }
                                        case "minecraft:tall_grass": {
                                            this.setBlock(position, ConverterFlattenChunk.UPPER_TALL_GRASS);
                                            continue;
                                        }
                                        case "minecraft:large_fern": {
                                            this.setBlock(position, ConverterFlattenChunk.UPPER_LARGE_FERN);
                                            continue;
                                        }
                                        case "minecraft:rose_bush": {
                                            this.setBlock(position, ConverterFlattenChunk.UPPER_ROSE_BUSH);
                                            continue;
                                        }
                                        case "minecraft:peony": {
                                            this.setBlock(position, ConverterFlattenChunk.UPPER_PEONY);
                                            continue;
                                        }
                                    }
                                }
                                continue;
                            }
                            case 176:
                            case 177: {
                                while (positionIterator.hasNext()) {
                                    final int position = positionIterator.nextInt() | yIndex;
                                    final MapType tile = this.getBlockEntity(position);
                                    if (tile == null) {
                                        continue;
                                    }
                                    final MapType blockState2 = this.getBlock(position);
                                    final int base = tile.getInt("Base");
                                    if (base == 15 || base < 0 || base >= 16) {
                                        continue;
                                    }
                                    final String state2 = ConverterFlattenChunk.getProperty(blockState2, (fixEntry.getIntKey() == 176) ? "rotation" : "facing") + "_" + base;
                                    final MapType update = ConverterFlattenChunk.BANNER_BLOCK_MAP.get(state2);
                                    if (update == null) {
                                        continue;
                                    }
                                    this.setBlock(position, update);
                                }
                                continue;
                            }
                        }
                    }
                }
            }
        }
        
        private MapType getBlockEntity(final int index) {
            return this.tileEntities.get(index);
        }
        
        private MapType removeBlockEntity(final int index) {
            return this.tileEntities.remove(index);
        }
        
        public static int relative(final int index, final Direction direction) {
            switch (direction.getAxis().ordinal()) {
                case 0: {
                    final int j = (index & 0xF) + direction.getAxisDirection().getStep();
                    return (j >= 0 && j <= 15) ? ((index & 0xFFFFFFF0) | j) : -1;
                }
                case 1: {
                    final int k = (index >> 8) + direction.getAxisDirection().getStep();
                    return (k >= 0 && k <= 255) ? ((index & 0xFF) | k << 8) : -1;
                }
                case 2: {
                    final int l = (index >> 4 & 0xF) + direction.getAxisDirection().getStep();
                    return (l >= 0 && l <= 15) ? ((index & 0xFFFFFF0F) | l << 4) : -1;
                }
                default: {
                    return -1;
                }
            }
        }
        
        private void setBlock(final int index, final MapType blockState) {
            if (index >= 0 && index <= 65535) {
                final Section section = this.getSection(index);
                if (section != null) {
                    section.setBlock(index & 0xFFF, blockState);
                }
            }
        }
        
        private Section getSection(final int index) {
            final int y = index >> 12;
            return (y < this.sections.length) ? this.sections[y] : null;
        }
        
        public MapType getBlock(final int i) {
            if (i >= 0 && i <= 65535) {
                final Section section = this.getSection(i);
                return (section == null) ? ConverterFlattenChunk.AIR : section.getBlock(i & 0xFFF);
            }
            return ConverterFlattenChunk.AIR;
        }
        
        public MapType writeBackToLevel() {
            if (this.tileEntities.isEmpty()) {
                this.level.remove("TileEntities");
            }
            else {
                final ListType tileEntities = Types.NBT.createEmptyList();
                final ObjectCollection<MapType> values = this.tileEntities.values();
                final ListType obj = tileEntities;
                Objects.requireNonNull(obj);
                values.forEach(obj::addMap);
                this.level.setList("TileEntities", tileEntities);
            }
            final MapType indices = Types.NBT.createEmptyMap();
            final ListType sections = Types.NBT.createEmptyList();
            for (final Section section : this.sections) {
                if (section != null) {
                    sections.addMap(section.writeBackToSection());
                    indices.setInts(Integer.toString(section.y), Arrays.copyOf(section.update.elements(), section.update.size()));
                }
            }
            this.level.setList("Sections", sections);
            final MapType upgradeData = Types.NBT.createEmptyMap();
            upgradeData.setByte("Sides", (byte)this.sides);
            upgradeData.setMap("Indices", indices);
            this.level.setMap("UpgradeData", upgradeData);
            return this.level;
        }
    }
    
    static class Section
    {
        final Palette palette;
        final MapType section;
        final boolean hasData;
        final Int2ObjectLinkedOpenHashMap<IntArrayList> toFix;
        final IntArrayList update;
        final int y;
        final int[] buffer;
        
        public Section(final MapType section) {
            this.palette = new Palette();
            this.toFix = new Int2ObjectLinkedOpenHashMap<IntArrayList>();
            this.update = new IntArrayList();
            this.buffer = new int[4096];
            this.section = section;
            this.y = section.getInt("Y");
            this.hasData = section.hasKey("Blocks", ObjectType.BYTE_ARRAY);
        }
        
        public MapType getBlock(final int index) {
            if (index >= 0 && index <= 4095) {
                final MapType state = this.palette.byId[this.buffer[index]];
                return (state == null) ? ConverterFlattenChunk.AIR : state;
            }
            return ConverterFlattenChunk.AIR;
        }
        
        public void setBlock(final int index, final MapType blockState) {
            this.buffer[index] = this.palette.getOrCreateId(blockState);
        }
        
        public int upgrade(int sides) {
            if (!this.hasData) {
                return sides;
            }
            final byte[] blocks = this.section.getBytes("Blocks");
            final DataLayer data = DataLayer.getOrNull(this.section.getBytes("Data"));
            final DataLayer add = DataLayer.getOrNull(this.section.getBytes("Add"));
            this.palette.getOrCreateId(ConverterFlattenChunk.AIR);
            for (int index = 0; index < 4096; ++index) {
                final int x = index & 0xF;
                final int z = index >> 4 & 0xF;
                int blockStateId = (blocks[index] & 0xFF) << 4;
                if (data != null) {
                    blockStateId |= data.get(index);
                }
                if (add != null) {
                    blockStateId |= add.get(index) << 12;
                }
                if (ConverterFlattenChunk.IDS_NEEDING_FIX[blockStateId >>> 4]) {
                    this.addFix(blockStateId >>> 4, index);
                }
                if (ConverterFlattenChunk.VIRTUAL[blockStateId >>> 4]) {
                    final int additionalSides = ConverterFlattenChunk.getSideMask(x == 0, x == 15, z == 0, z == 15);
                    if (additionalSides == 0) {
                        this.update.add(index);
                    }
                    else {
                        sides |= additionalSides;
                    }
                }
                this.setBlock(index, HelperBlockFlatteningV1450.getNBTForId(blockStateId));
            }
            return sides;
        }
        
        private void addFix(final int block, final int index) {
            this.toFix.computeIfAbsent(block, keyInMap -> new IntArrayList()).add(index);
        }
        
        public MapType writeBackToSection() {
            if (!this.hasData) {
                return this.section;
            }
            this.section.setList("Palette", this.palette.paletteStates.copy());
            final int bitSize = Math.max(4, DataFixUtils.ceillog2(this.palette.size()));
            final PackedBitStorage packedIds = new PackedBitStorage(bitSize, 4096);
            for (int index = 0; index < this.buffer.length; ++index) {
                packedIds.set(index, this.buffer[index]);
            }
            this.section.setLongs("BlockStates", packedIds.getRaw());
            this.section.remove("Blocks");
            this.section.remove("Data");
            this.section.remove("Add");
            return this.section;
        }
        
        static final class Palette extends Reference2IntOpenHashMap<MapType>
        {
            final ListType paletteStates;
            private MapType[] byId;
            private MapType last;
            
            Palette() {
                this.paletteStates = Types.NBT.createEmptyList();
                this.byId = new MapType[4];
                this.last = null;
            }
            
            private int find(final MapType k) {
                if (k == null) {
                    return super.containsNullKey ? super.n : (-(super.n + 1));
                }
                final Object[] key = super.key;
                int pos;
                MapType curr;
                if ((curr = (MapType)key[pos = (HashCommon.mix(System.identityHashCode(k)) & super.mask)]) == null) {
                    return -(pos + 1);
                }
                if (k == curr) {
                    return pos;
                }
                while ((curr = (MapType)key[pos = (pos + 1 & super.mask)]) != null) {
                    if (k == curr) {
                        return pos;
                    }
                }
                return -(pos + 1);
            }
            
            private void insert(final int pos, final MapType k, final int v) {
                if (pos == super.n) {
                    super.containsNullKey = true;
                }
                super.key[pos] = k;
                super.value[pos] = v;
                if (super.size++ >= super.maxFill) {
                    this.rehash(HashCommon.arraySize(super.size + 1, super.f));
                }
            }
            
            public int getOrCreateId(final MapType k) {
                if (k == this.last) {
                    return super.size - 1;
                }
                final int pos = this.find(k);
                if (pos >= 0) {
                    return super.value[pos];
                }
                final int insert = super.size;
                MapType inPalette = k;
                if ("%%FILTER_ME%%".equals(ConverterFlattenChunk.getName(k))) {
                    inPalette = ConverterFlattenChunk.AIR;
                }
                if (insert >= this.byId.length) {
                    (this.byId = Arrays.copyOf(this.byId, this.byId.length * 2))[insert] = k;
                }
                else {
                    this.byId[insert] = k;
                }
                this.paletteStates.addMap(inPalette);
                this.insert(-pos - 1, this.last = k, insert);
                return insert;
            }
        }
    }
}
