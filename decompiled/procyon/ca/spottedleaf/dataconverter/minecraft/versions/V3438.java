// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.tileentity.ConverterAbstractTileEntityRename;
import java.util.HashMap;
import java.util.Map;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3438
{
    public static final int VERSION = 3438;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.copyWalkers(3438, "minecraft:suspicious_sand", "minecraft:brushable_block");
        ConverterAbstractTileEntityRename.register(3438, new HashMap<Object, String>((Map<? extends K, ? extends String>)Map.of("minecraft:suspicious_sand", "minecraft:brushable_block"))::get);
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:brushable_block", new DataConverter<MapType, MapType>(3438) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                RenameHelper.renameSingle(data, "loot_table", "LootTable");
                RenameHelper.renameSingle(data, "loot_table_seed", "LootTableSeed");
                return null;
            }
        });
        ConverterAbstractItemRename.register(3438, new HashMap<Object, String>((Map<? extends K, ? extends String>)Map.of("minecraft:pottery_shard_archer", "minecraft:archer_pottery_shard", "minecraft:pottery_shard_prize", "minecraft:prize_pottery_shard", "minecraft:pottery_shard_arms_up", "minecraft:arms_up_pottery_shard", "minecraft:pottery_shard_skull", "minecraft:skull_pottery_shard"))::get);
    }
    
    private V3438() {
    }
}
