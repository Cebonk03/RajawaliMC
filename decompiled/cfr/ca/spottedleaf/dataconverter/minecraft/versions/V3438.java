/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.tileentity.ConverterAbstractTileEntityRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.HashMap;
import java.util.Map;

public final class V3438 {
    public static final int VERSION = 3438;
    private static transient /* synthetic */ String zHIPhCYALJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.TILE_ENTITY.copyWalkers(3438, "minecraft:suspicious_sand", "minecraft:brushable_block");
        ConverterAbstractTileEntityRename.register(3438, new HashMap<String, String>(Map.of("minecraft:suspicious_sand", "minecraft:brushable_block"))::get);
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:brushable_block", new DataConverter<MapType, MapType>(3438){
            private static transient /* synthetic */ String dmbUdBqDqz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                RenameHelper.renameSingle(data, "loot_table", "LootTable");
                RenameHelper.renameSingle(data, "loot_table_seed", "LootTableSeed");
                return null;
            }
        });
        ConverterAbstractItemRename.register(3438, new HashMap<String, String>(Map.of("minecraft:pottery_shard_archer", "minecraft:archer_pottery_shard", "minecraft:pottery_shard_prize", "minecraft:prize_pottery_shard", "minecraft:pottery_shard_arms_up", "minecraft:arms_up_pottery_shard", "minecraft:pottery_shard_skull", "minecraft:skull_pottery_shard"))::get);
    }

    private V3438() {
    }
}

