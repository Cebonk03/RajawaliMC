// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.minecraft.hooks.DataHookValueTypeEnforceNamespaced;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1125
{
    private static final int VERSION = 1125;
    private static final int BED_BLOCK_ID = 416;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1125) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType level = data.getMap("Level");
                if (level == null) {
                    return null;
                }
                final int chunkX = level.getInt("xPos");
                final int chunkZ = level.getInt("zPos");
                final ListType sections = level.getList("Sections", ObjectType.MAP);
                if (sections == null) {
                    return null;
                }
                ListType tileEntities = level.getList("TileEntities", ObjectType.MAP);
                if (tileEntities == null) {
                    tileEntities = Types.NBT.createEmptyList();
                    level.setList("TileEntities", tileEntities);
                }
                for (int i = 0, len = sections.size(); i < len; ++i) {
                    final MapType section = sections.getMap(i);
                    final byte sectionY = section.getByte("Y");
                    final byte[] blocks = section.getBytes("Blocks");
                    if (blocks != null) {
                        for (int blockIndex = 0; blockIndex < blocks.length; ++blockIndex) {
                            if (416 == (blocks[blockIndex] & 0xFF) << 4) {
                                final int localX = blockIndex & 0xF;
                                final int localZ = blockIndex >> 4 & 0xF;
                                final int localY = blockIndex >> 8 & 0xF;
                                final MapType newTile = Types.NBT.createEmptyMap();
                                newTile.setString("id", "minecraft:bed");
                                newTile.setInt("x", localX + (chunkX << 4));
                                newTile.setInt("y", localY + (sectionY << 4));
                                newTile.setInt("z", localZ + (chunkZ << 4));
                                newTile.setShort("color", (short)14);
                                tileEntities.addMap(newTile);
                            }
                        }
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:bed", new DataConverter<MapType, MapType>(1125) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (data.getShort("Damage") == 0) {
                    data.setShort("Damage", (short)14);
                }
                return null;
            }
        });
        MCTypeRegistry.ADVANCEMENTS.addStructureWalker(1125, (data, fromVersion, toVersion) -> {
            WalkerUtils.convertKeys(MCTypeRegistry.BIOME, data.getMap("minecraft:adventure/adventuring_time"), "criteria", fromVersion, toVersion);
            WalkerUtils.convertKeys(MCTypeRegistry.ENTITY_NAME, data.getMap("minecraft:adventure/kill_a_mob"), "criteria", fromVersion, toVersion);
            WalkerUtils.convertKeys(MCTypeRegistry.ENTITY_NAME, data.getMap("minecraft:adventure/kill_all_mobs"), "criteria", fromVersion, toVersion);
            WalkerUtils.convertKeys(MCTypeRegistry.ENTITY_NAME, data.getMap("minecraft:adventure/bred_all_animals"), "criteria", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.BIOME.addStructureHook(1125, new DataHookValueTypeEnforceNamespaced());
    }
    
    private V1125() {
    }
}
