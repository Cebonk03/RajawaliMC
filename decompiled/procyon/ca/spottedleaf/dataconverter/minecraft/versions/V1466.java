// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1466
{
    private static final int VERSION = 1466;
    
    private static short packOffsetCoordinates(final int x, final int y, final int z) {
        return (short)((x & 0xF) | (y & 0xF) << 4 | (z & 0xF) << 8);
    }
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1466) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType level = data.getMap("Level");
                if (level == null) {
                    return null;
                }
                final boolean terrainPopulated = level.getBoolean("TerrainPopulated");
                final boolean lightPopulated = level.getBoolean("LightPopulated") || level.getNumber("LightPopulated") == null;
                final String newStatus = terrainPopulated ? (lightPopulated ? "mobs_spawned" : "decorated") : "carved";
                level.setString("Status", newStatus);
                level.setBoolean("hasLegacyStructureData", true);
                final byte[] biomes = level.getBytes("Biomes");
                if (biomes != null) {
                    final int[] newBiomes = new int[256];
                    for (int i = 0, len = Math.min(newBiomes.length, biomes.length); i < len; ++i) {
                        newBiomes[i] = (biomes[i] & 0xFF);
                    }
                    level.setInts("Biomes", newBiomes);
                }
                final ListType ticks = level.getList("TileTicks", ObjectType.MAP);
                if (ticks != null) {
                    final ListType sections = Types.NBT.createEmptyList();
                    final ListType[] sectionAccess = new ListType[16];
                    for (int j = 0; j < sectionAccess.length; ++j) {
                        sections.addList(sectionAccess[j] = Types.NBT.createEmptyList());
                    }
                    level.setList("ToBeTicked", sections);
                    for (int j = 0, len2 = ticks.size(); j < len2; ++j) {
                        final MapType tick = ticks.getMap(j);
                        final int x = tick.getInt("x");
                        final int y = tick.getInt("y");
                        final int z = tick.getInt("z");
                        final short coordinate = V1466.packOffsetCoordinates(x, y, z);
                        sectionAccess[y >> 4].addShort(coordinate);
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.CHUNK.addStructureWalker(1466, (data, fromVersion, toVersion) -> {
            final MapType level = data.getMap("Level");
            if (level == null) {
                return null;
            }
            else {
                WalkerUtils.convertList(MCTypeRegistry.ENTITY, level, "Entities", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.TILE_ENTITY, level, "TileEntities", fromVersion, toVersion);
                final ListType tileTicks = level.getList("TileTicks", ObjectType.MAP);
                if (tileTicks != null) {
                    for (int i = 0, len = tileTicks.size(); i < len; ++i) {
                        final MapType tileTick = tileTicks.getMap(i);
                        WalkerUtils.convert(MCTypeRegistry.BLOCK_NAME, tileTick, "i", fromVersion, toVersion);
                    }
                }
                final ListType sections = level.getList("Sections", ObjectType.MAP);
                if (sections != null) {
                    for (int j = 0, len2 = sections.size(); j < len2; ++j) {
                        final MapType section = sections.getMap(j);
                        WalkerUtils.convertList(MCTypeRegistry.BLOCK_STATE, section, "Palette", fromVersion, toVersion);
                    }
                }
                WalkerUtils.convertValues(MCTypeRegistry.STRUCTURE_FEATURE, level.getMap("Structures"), "Starts", fromVersion, toVersion);
                return null;
            }
        });
        MCTypeRegistry.STRUCTURE_FEATURE.addStructureWalker(1466, (data, fromVersion, toVersion) -> {
            final ListType list = data.getList("Children", ObjectType.MAP);
            if (list != null) {
                for (int k = 0, len3 = list.size(); k < len3; ++k) {
                    final MapType child = list.getMap(k);
                    WalkerUtils.convert(MCTypeRegistry.BLOCK_STATE, child, "CA", fromVersion, toVersion);
                    WalkerUtils.convert(MCTypeRegistry.BLOCK_STATE, child, "CB", fromVersion, toVersion);
                    WalkerUtils.convert(MCTypeRegistry.BLOCK_STATE, child, "CC", fromVersion, toVersion);
                    WalkerUtils.convert(MCTypeRegistry.BLOCK_STATE, child, "CD", fromVersion, toVersion);
                }
            }
            WalkerUtils.convert(MCTypeRegistry.BIOME, data, "biome", fromVersion, toVersion);
            return null;
        });
    }
    
    private V1466() {
    }
}
