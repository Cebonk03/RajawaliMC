// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.stream.Collector;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import com.google.common.collect.Lists;
import java.util.Locale;
import com.google.common.collect.Maps;
import com.google.common.base.Splitter;
import com.mojang.serialization.Dynamic;
import ca.spottedleaf.dataconverter.types.nbt.NBTMapType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import com.google.gson.JsonParser;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Map;

public final class V1506
{
    private static final int VERSION = 1506;
    static final Map<String, String> MAP;
    
    public static void register() {
        MCTypeRegistry.LEVEL.addStructureConverter(new DataConverter<MapType, MapType>(1506) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String generatorOptions = data.getString("generatorOptions");
                final String generatorName = data.getString("generatorName");
                if ("flat".equalsIgnoreCase(generatorName)) {
                    data.setMap("generatorOptions", V1506.convert((generatorOptions == null) ? "" : generatorOptions));
                }
                else if ("buffet".equalsIgnoreCase(generatorName) && generatorOptions != null) {
                    data.setGeneric("generatorOptions", Types.JSON.convertFromBaseToGeneric(JsonParser.parseString(generatorOptions), data.getTypeUtil()));
                }
                return null;
            }
        });
    }
    
    private static MapType convert(final String param0) {
        final Dynamic<Tag> dynamic = convert(param0, (DynamicOps<Tag>)NbtOps.INSTANCE);
        return new NBTMapType(dynamic.getValue());
    }
    
    private static <T> Dynamic<T> convert(final String generatorSettings, final DynamicOps<T> ops) {
        final Iterator<String> splitSettings = Splitter.on(';').split(generatorSettings).iterator();
        String biome = "minecraft:plains";
        final Map<String, Map<String, String>> structures = (Map<String, Map<String, String>>)Maps.newHashMap();
        List<Pair<Integer, String>> layers;
        if (!generatorSettings.isEmpty() && splitSettings.hasNext()) {
            layers = getLayersInfoFromString(splitSettings.next());
            if (!layers.isEmpty()) {
                if (splitSettings.hasNext()) {
                    biome = V1506.MAP.getOrDefault(splitSettings.next(), "minecraft:plains");
                }
                if (splitSettings.hasNext()) {
                    final String[] split;
                    final String[] structuresSplit = split = splitSettings.next().toLowerCase(Locale.ROOT).split(",");
                    for (final String structureString : split) {
                        final String[] structureInfo = structureString.split("\\(", 2);
                        if (!structureInfo[0].isEmpty()) {
                            structures.put(structureInfo[0], (Map<String, String>)Maps.newHashMap());
                            if (structureInfo.length > 1 && structureInfo[1].endsWith(")") && structureInfo[1].length() > 1) {
                                final String[] split2;
                                final String[] var7 = split2 = structureInfo[1].substring(0, structureInfo[1].length() - 1).split(" ");
                                for (final String var8 : split2) {
                                    final String[] var9 = var8.split("=", 2);
                                    if (var9.length == 2) {
                                        structures.get(structureInfo[0]).put(var9[0], var9[1]);
                                    }
                                }
                            }
                        }
                    }
                }
                else {
                    structures.put("village", (Map<String, String>)Maps.newHashMap());
                }
            }
        }
        else {
            layers = (List<Pair<Integer, String>>)Lists.newArrayList();
            layers.add(Pair.of(1, "minecraft:bedrock"));
            layers.add(Pair.of(2, "minecraft:dirt"));
            layers.add(Pair.of(1, "minecraft:grass_block"));
            structures.put("village", (Map<String, String>)Maps.newHashMap());
        }
        final T layerTag = ops.createList(layers.stream().map(param1x -> ops.createMap(ImmutableMap.of(ops.createString("height"), ops.createInt(param1x.getFirst()), ops.createString("block"), ops.createString(param1x.getSecond())))));
        final T structuresTag = ops.createMap(structures.entrySet().stream().map(param1x -> Pair.of(ops.createString(param1x.getKey().toLowerCase(Locale.ROOT)), (Object)ops.createMap((Map<S, S>)param1x.getValue().entrySet().stream().map(param1xx -> Pair.of(ops.createString(param1xx.getKey()), ops.createString(param1xx.getValue()))).collect(Collectors.toMap((Function<? super Object, ?>)Pair::getFirst, (Function<? super Object, ?>)Pair::getSecond))))).collect(Collectors.toMap((Function<? super Object, ? extends T>)Pair::getFirst, (Function<? super Object, ? extends T>)Pair::getSecond)));
        return new Dynamic<T>(ops, ops.createMap(ImmutableMap.of(ops.createString("layers"), layerTag, ops.createString("biome"), ops.createString(biome), ops.createString("structures"), structuresTag)));
    }
    
    private static Pair<Integer, String> getLayerInfoFromString(final String layerString) {
        final String[] split = layerString.split("\\*", 2);
        int layerCount = 0;
        Label_0030: {
            if (split.length == 2) {
                try {
                    layerCount = Integer.parseInt(split[0]);
                    break Label_0030;
                }
                catch (final NumberFormatException ex) {
                    return null;
                }
            }
            layerCount = 1;
        }
        final String blockName = split[split.length - 1];
        return Pair.of(layerCount, blockName);
    }
    
    private static List<Pair<Integer, String>> getLayersInfoFromString(final String layersString) {
        final List<Pair<Integer, String>> ret = new ArrayList<Pair<Integer, String>>();
        final String[] split;
        final String[] layers = split = layersString.split(",");
        for (final String layerString : split) {
            final Pair<Integer, String> layer = getLayerInfoFromString(layerString);
            if (layer == null) {
                return Collections.emptyList();
            }
            ret.add(layer);
        }
        return ret;
    }
    
    private V1506() {
    }
    
    static {
        (MAP = new HashMap<String, String>()).put("0", "minecraft:ocean");
        V1506.MAP.put("1", "minecraft:plains");
        V1506.MAP.put("2", "minecraft:desert");
        V1506.MAP.put("3", "minecraft:mountains");
        V1506.MAP.put("4", "minecraft:forest");
        V1506.MAP.put("5", "minecraft:taiga");
        V1506.MAP.put("6", "minecraft:swamp");
        V1506.MAP.put("7", "minecraft:river");
        V1506.MAP.put("8", "minecraft:nether");
        V1506.MAP.put("9", "minecraft:the_end");
        V1506.MAP.put("10", "minecraft:frozen_ocean");
        V1506.MAP.put("11", "minecraft:frozen_river");
        V1506.MAP.put("12", "minecraft:snowy_tundra");
        V1506.MAP.put("13", "minecraft:snowy_mountains");
        V1506.MAP.put("14", "minecraft:mushroom_fields");
        V1506.MAP.put("15", "minecraft:mushroom_field_shore");
        V1506.MAP.put("16", "minecraft:beach");
        V1506.MAP.put("17", "minecraft:desert_hills");
        V1506.MAP.put("18", "minecraft:wooded_hills");
        V1506.MAP.put("19", "minecraft:taiga_hills");
        V1506.MAP.put("20", "minecraft:mountain_edge");
        V1506.MAP.put("21", "minecraft:jungle");
        V1506.MAP.put("22", "minecraft:jungle_hills");
        V1506.MAP.put("23", "minecraft:jungle_edge");
        V1506.MAP.put("24", "minecraft:deep_ocean");
        V1506.MAP.put("25", "minecraft:stone_shore");
        V1506.MAP.put("26", "minecraft:snowy_beach");
        V1506.MAP.put("27", "minecraft:birch_forest");
        V1506.MAP.put("28", "minecraft:birch_forest_hills");
        V1506.MAP.put("29", "minecraft:dark_forest");
        V1506.MAP.put("30", "minecraft:snowy_taiga");
        V1506.MAP.put("31", "minecraft:snowy_taiga_hills");
        V1506.MAP.put("32", "minecraft:giant_tree_taiga");
        V1506.MAP.put("33", "minecraft:giant_tree_taiga_hills");
        V1506.MAP.put("34", "minecraft:wooded_mountains");
        V1506.MAP.put("35", "minecraft:savanna");
        V1506.MAP.put("36", "minecraft:savanna_plateau");
        V1506.MAP.put("37", "minecraft:badlands");
        V1506.MAP.put("38", "minecraft:wooded_badlands_plateau");
        V1506.MAP.put("39", "minecraft:badlands_plateau");
        V1506.MAP.put("40", "minecraft:small_end_islands");
        V1506.MAP.put("41", "minecraft:end_midlands");
        V1506.MAP.put("42", "minecraft:end_highlands");
        V1506.MAP.put("43", "minecraft:end_barrens");
        V1506.MAP.put("44", "minecraft:warm_ocean");
        V1506.MAP.put("45", "minecraft:lukewarm_ocean");
        V1506.MAP.put("46", "minecraft:cold_ocean");
        V1506.MAP.put("47", "minecraft:deep_warm_ocean");
        V1506.MAP.put("48", "minecraft:deep_lukewarm_ocean");
        V1506.MAP.put("49", "minecraft:deep_cold_ocean");
        V1506.MAP.put("50", "minecraft:deep_frozen_ocean");
        V1506.MAP.put("127", "minecraft:the_void");
        V1506.MAP.put("129", "minecraft:sunflower_plains");
        V1506.MAP.put("130", "minecraft:desert_lakes");
        V1506.MAP.put("131", "minecraft:gravelly_mountains");
        V1506.MAP.put("132", "minecraft:flower_forest");
        V1506.MAP.put("133", "minecraft:taiga_mountains");
        V1506.MAP.put("134", "minecraft:swamp_hills");
        V1506.MAP.put("140", "minecraft:ice_spikes");
        V1506.MAP.put("149", "minecraft:modified_jungle");
        V1506.MAP.put("151", "minecraft:modified_jungle_edge");
        V1506.MAP.put("155", "minecraft:tall_birch_forest");
        V1506.MAP.put("156", "minecraft:tall_birch_hills");
        V1506.MAP.put("157", "minecraft:dark_forest_hills");
        V1506.MAP.put("158", "minecraft:snowy_taiga_mountains");
        V1506.MAP.put("160", "minecraft:giant_spruce_taiga");
        V1506.MAP.put("161", "minecraft:giant_spruce_taiga_hills");
        V1506.MAP.put("162", "minecraft:modified_gravelly_mountains");
        V1506.MAP.put("163", "minecraft:shattered_savanna");
        V1506.MAP.put("164", "minecraft:shattered_savanna_plateau");
        V1506.MAP.put("165", "minecraft:eroded_badlands");
        V1506.MAP.put("166", "minecraft:modified_wooded_badlands_plateau");
        V1506.MAP.put("167", "minecraft:modified_badlands_plateau");
    }
}
