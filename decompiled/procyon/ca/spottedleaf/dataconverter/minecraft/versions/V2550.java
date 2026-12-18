// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import com.google.common.collect.ImmutableMap;
import org.apache.commons.lang3.math.NumberUtils;
import java.util.Iterator;
import java.util.HashMap;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;
import java.util.Locale;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Map;

public final class V2550
{
    private static final int VERSION = 2550;
    private static final Map<String, StructureFeatureConfiguration> DEFAULTS;
    
    public static void register() {
        MCTypeRegistry.WORLD_GEN_SETTINGS.addStructureConverter(new DataConverter<MapType, MapType>(2550) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final long seed = data.getLong("RandomSeed");
                String generatorName = data.getString("generatorName");
                if (generatorName != null) {
                    generatorName = generatorName.toLowerCase(Locale.ROOT);
                }
                String legacyCustomOptions = data.getString("legacy_custom_options");
                if (legacyCustomOptions == null) {
                    legacyCustomOptions = ("customized".equals(generatorName) ? data.getString("generatorOptions") : null);
                }
                boolean caves = false;
                MapType generator;
                if ("customized".equals(generatorName) || generatorName == null) {
                    generator = V2550.defaultOverworld(seed);
                }
                else {
                    final String s = generatorName;
                    switch (s) {
                        case "flat": {
                            final MapType generatorOptions = data.getMap("generatorOptions");
                            final MapType structures = V2550.fixFlatStructures(generatorOptions);
                            final MapType settings = Types.NBT.createEmptyMap();
                            generator = Types.NBT.createEmptyMap();
                            generator.setString("type", "minecraft:flat");
                            generator.setMap("settings", settings);
                            settings.setMap("structures", structures);
                            ListType layers = generatorOptions.getList("layers", ObjectType.MAP);
                            if (layers == null) {
                                layers = Types.NBT.createEmptyList();
                                final int[] heights = { 1, 2, 1 };
                                final String[] blocks = { "minecraft:bedrock", "minecraft:dirt", "minecraft:grass_block" };
                                for (int i = 0; i < 3; ++i) {
                                    final MapType layer = Types.NBT.createEmptyMap();
                                    layer.setInt("height", heights[i]);
                                    layer.setString("block", blocks[i]);
                                    layers.addMap(layer);
                                }
                            }
                            settings.setList("layers", layers);
                            settings.setString("biome", generatorOptions.getString("biome", "minecraft:plains"));
                            break;
                        }
                        case "debug_all_block_states": {
                            generator = Types.NBT.createEmptyMap();
                            generator.setString("type", "minecraft:debug");
                            break;
                        }
                        case "buffet": {
                            final MapType generatorOptions = data.getMap("generatorOptions");
                            final MapType chunkGenerator = (generatorOptions == null) ? null : generatorOptions.getMap("chunk_generator");
                            final String chunkGeneratorType = (chunkGenerator == null) ? null : chunkGenerator.getString("type");
                            String newType;
                            if ("minecraft:caves".equals(chunkGeneratorType)) {
                                newType = "minecraft:caves";
                                caves = true;
                            }
                            else if ("minecraft:floating_islands".equals(chunkGeneratorType)) {
                                newType = "minecraft:floating_islands";
                            }
                            else {
                                newType = "minecraft:overworld";
                            }
                            MapType biomeSource = (generatorOptions == null) ? null : generatorOptions.getMap("biome_source");
                            if (biomeSource == null) {
                                biomeSource = Types.NBT.createEmptyMap();
                                biomeSource.setString("type", "minecraft:fixed");
                            }
                            if ("minecraft:fixed".equals(biomeSource.getString("type"))) {
                                final MapType options = biomeSource.getMap("options");
                                final ListType biomes = (options == null) ? null : options.getList("biomes", ObjectType.STRING);
                                final String biome = (biomes == null || biomes.size() == 0) ? "minecraft:ocean" : biomes.getString(0);
                                biomeSource.remove("options");
                                biomeSource.setString("biome", biome);
                            }
                            generator = V2550.noise(seed, newType, biomeSource);
                            break;
                        }
                        default: {
                            final boolean defaultGen = generatorName.equals("default");
                            final boolean default11Gen = generatorName.equals("default_1_1") || (defaultGen && data.getInt("generatorVersion") == 0);
                            final boolean amplified = generatorName.equals("amplified");
                            final boolean largeBiomes = generatorName.equals("largebiomes");
                            generator = V2550.noise(seed, amplified ? "minecraft:amplified" : "minecraft:overworld", V2550.vanillaBiomeSource(seed, default11Gen, largeBiomes));
                            break;
                        }
                    }
                }
                final boolean mapFeatures = data.getBoolean("MapFeatures", true);
                final boolean bonusChest = data.getBoolean("BonusChest", false);
                final MapType ret = Types.NBT.createEmptyMap();
                ret.setLong("seed", seed);
                ret.setBoolean("generate_features", mapFeatures);
                ret.setBoolean("bonus_chest", bonusChest);
                ret.setMap("dimensions", V2550.vanillaLevels(seed, generator, caves));
                if (legacyCustomOptions != null) {
                    ret.setString("legacy_custom_options", legacyCustomOptions);
                }
                return ret;
            }
        });
    }
    
    public static MapType noise(final long seed, final String worldType, final MapType biomeSource) {
        final MapType ret = Types.NBT.createEmptyMap();
        ret.setString("type", "minecraft:noise");
        ret.setMap("biome_source", biomeSource);
        ret.setLong("seed", seed);
        ret.setString("settings", worldType);
        return ret;
    }
    
    public static MapType vanillaBiomeSource(final long seed, final boolean default11Gen, final boolean largeBiomes) {
        final MapType ret = Types.NBT.createEmptyMap();
        ret.setString("type", "minecraft:vanilla_layered");
        ret.setLong("seed", seed);
        ret.setBoolean("large_biomes", largeBiomes);
        if (default11Gen) {
            ret.setBoolean("legacy_biome_init_layer", default11Gen);
        }
        return ret;
    }
    
    public static MapType fixFlatStructures(final MapType generatorOptions) {
        int distance = 32;
        int spread = 3;
        int count = 128;
        boolean stronghold = false;
        final Map<String, StructureFeatureConfiguration> newStructures = new HashMap<String, StructureFeatureConfiguration>();
        if (generatorOptions == null) {
            stronghold = true;
            newStructures.put("minecraft:village", V2550.DEFAULTS.get("minecraft:village"));
        }
        final MapType oldStructures = (generatorOptions == null) ? null : generatorOptions.getMap("structures");
        if (oldStructures != null) {
            for (final String structureName : oldStructures.keys()) {
                final MapType structureValues = oldStructures.getMap(structureName);
                if (structureValues == null) {
                    continue;
                }
                for (final String structureValueKey : structureValues.keys()) {
                    final String structureValue = structureValues.getString(structureValueKey);
                    if ("stronghold".equals(structureName)) {
                        stronghold = true;
                        final String s = structureValueKey;
                        switch (s) {
                            case "distance": {
                                distance = getInt(structureValue, distance, 1);
                                continue;
                            }
                            case "spread": {
                                spread = getInt(structureValue, spread, 1);
                                continue;
                            }
                            case "count": {
                                count = getInt(structureValue, count, 1);
                                continue;
                            }
                        }
                    }
                    else {
                        final String s2 = structureValueKey;
                        int n2 = -1;
                        switch (s2.hashCode()) {
                            case 288459765: {
                                if (s2.equals("distance")) {
                                    n2 = 0;
                                    break;
                                }
                                break;
                            }
                            case -2116852922: {
                                if (s2.equals("separation")) {
                                    n2 = 1;
                                    break;
                                }
                                break;
                            }
                            case -2012158909: {
                                if (s2.equals("spacing")) {
                                    n2 = 2;
                                    break;
                                }
                                break;
                            }
                        }
                        final String s3;
                        int n3;
                        switch (n2) {
                            case 0:
                                Label_0706: {
                                    s3 = structureName;
                                    n3 = -1;
                                    switch (s3.hashCode()) {
                                        case 460367020: {
                                            if (s3.equals("village")) {
                                                n3 = 0;
                                                break;
                                            }
                                            break;
                                        }
                                        case -107033518: {
                                            if (s3.equals("biome_1")) {
                                                n3 = 1;
                                                break;
                                            }
                                            break;
                                        }
                                        case -1606796090: {
                                            if (s3.equals("endcity")) {
                                                n3 = 2;
                                                break;
                                            }
                                            break;
                                        }
                                        case 835798799: {
                                            if (s3.equals("mansion")) {
                                                n3 = 3;
                                                break;
                                            }
                                            break;
                                        }
                                    }
                                    switch (n3) {
                                        case 0: {
                                            setSpacing(newStructures, "minecraft:village", structureValue, 9);
                                            break Label_0706;
                                        }
                                        case 1: {
                                            setSpacing(newStructures, "minecraft:desert_pyramid", structureValue, 9);
                                            setSpacing(newStructures, "minecraft:igloo", structureValue, 9);
                                            setSpacing(newStructures, "minecraft:jungle_pyramid", structureValue, 9);
                                            setSpacing(newStructures, "minecraft:swamp_hut", structureValue, 9);
                                            setSpacing(newStructures, "minecraft:pillager_outpost", structureValue, 9);
                                            break Label_0706;
                                        }
                                        case 2: {
                                            setSpacing(newStructures, "minecraft:endcity", structureValue, 1);
                                            break Label_0706;
                                        }
                                        case 3: {
                                            setSpacing(newStructures, "minecraft:mansion", structureValue, 1);
                                            break Label_0706;
                                        }
                                    }
                                    break;
                                }
                            case 1: {
                                if ("oceanmonument".equals(structureName)) {
                                    final StructureFeatureConfiguration structure = newStructures.getOrDefault("minecraft:monument", V2550.DEFAULTS.get("minecraft:monument"));
                                    final int newSpacing = getInt(structureValue, structure.separation, 1);
                                    newStructures.put("minecraft:monument", new StructureFeatureConfiguration(newSpacing, structure.separation, structure.salt));
                                    continue;
                                }
                                continue;
                            }
                            case 2: {
                                if ("oceanmonument".equals(structureName)) {
                                    setSpacing(newStructures, "minecraft:monument", structureValue, 1);
                                    continue;
                                }
                                continue;
                            }
                        }
                    }
                }
            }
        }
        final MapType ret = Types.NBT.createEmptyMap();
        final MapType structuresSerialized = Types.NBT.createEmptyMap();
        ret.setMap("structures", structuresSerialized);
        for (final String key : newStructures.keySet()) {
            structuresSerialized.setMap(key, newStructures.get(key).serialize());
        }
        if (stronghold) {
            final MapType strongholdData = Types.NBT.createEmptyMap();
            ret.setMap("stronghold", strongholdData);
            strongholdData.setInt("distance", distance);
            strongholdData.setInt("spread", spread);
            strongholdData.setInt("count", count);
        }
        return ret;
    }
    
    public static MapType vanillaLevels(final long seed, final MapType generator, final boolean caves) {
        final MapType ret = Types.NBT.createEmptyMap();
        final MapType overworld = Types.NBT.createEmptyMap();
        final MapType nether = Types.NBT.createEmptyMap();
        final MapType end = Types.NBT.createEmptyMap();
        ret.setMap("minecraft:overworld", overworld);
        ret.setMap("minecraft:the_nether", nether);
        ret.setMap("minecraft:the_end", end);
        overworld.setString("type", caves ? "minecraft:overworld_caves" : "minecraft:overworld");
        overworld.setMap("generator", generator);
        nether.setString("type", "minecraft:the_nether");
        final MapType netherBiomeSource = Types.NBT.createEmptyMap();
        netherBiomeSource.setString("type", "minecraft:multi_noise");
        netherBiomeSource.setLong("seed", seed);
        netherBiomeSource.setString("preset", "minecraft:nether");
        nether.setMap("generator", noise(seed, "minecraft:nether", netherBiomeSource));
        end.setString("type", "minecraft:the_end");
        final MapType endBiomeSource = Types.NBT.createEmptyMap();
        endBiomeSource.setString("type", "minecraft:the_end");
        endBiomeSource.setLong("seed", seed);
        end.setMap("generator", noise(seed, "minecraft:end", endBiomeSource));
        return ret;
    }
    
    public static MapType defaultOverworld(final long seed) {
        return noise(seed, "minecraft:overworld", vanillaBiomeSource(seed, false, false));
    }
    
    private static int getInt(final String value, final int dfl) {
        return NumberUtils.toInt(value, dfl);
    }
    
    private static int getInt(final String value, final int dfl, final int minVal) {
        return Math.max(minVal, getInt(value, dfl));
    }
    
    private static void setSpacing(final Map<String, StructureFeatureConfiguration> structures, final String structureName, final String value, final int minVal) {
        final StructureFeatureConfiguration structure = structures.getOrDefault(structureName, V2550.DEFAULTS.get(structureName));
        final int newSpacing = getInt(value, structure.spacing, minVal);
        structures.put(structureName, new StructureFeatureConfiguration(newSpacing, structure.separation, structure.salt));
    }
    
    private V2550() {
    }
    
    static {
        DEFAULTS = new HashMap<String, StructureFeatureConfiguration>(ImmutableMap.builder().put("minecraft:village", new StructureFeatureConfiguration(32, 8, 10387312)).put("minecraft:desert_pyramid", new StructureFeatureConfiguration(32, 8, 14357617)).put("minecraft:igloo", new StructureFeatureConfiguration(32, 8, 14357618)).put("minecraft:jungle_pyramid", new StructureFeatureConfiguration(32, 8, 14357619)).put("minecraft:swamp_hut", new StructureFeatureConfiguration(32, 8, 14357620)).put("minecraft:pillager_outpost", new StructureFeatureConfiguration(32, 8, 165745296)).put("minecraft:monument", new StructureFeatureConfiguration(32, 5, 10387313)).put("minecraft:endcity", new StructureFeatureConfiguration(20, 11, 10387313)).put("minecraft:mansion", new StructureFeatureConfiguration(80, 20, 10387319)).build());
    }
    
    record StructureFeatureConfiguration(int spacing, int separation, int salt) {
        public MapType serialize() {
            final MapType ret = Types.NBT.createEmptyMap();
            ret.setInt("spacing", this.spacing);
            ret.setInt("separation", this.separation);
            ret.setInt("salt", this.salt);
            return ret;
        }
    }
}
