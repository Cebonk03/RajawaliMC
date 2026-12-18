// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Set;

public final class V3825
{
    private static final int VERSION = 3825;
    private static final Set<String> BANNER_NAMES;
    private static final Set<String> MAP_NAMES;
    
    public static void register() {
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(3825) {
            private static void convertName(final MapType components, final Set<String> standardNames) {
                final String customName = components.getString("minecraft:custom_name");
                if (customName == null) {
                    return;
                }
                final String translation = ComponentUtils.retrieveTranslationString(customName);
                if (translation == null) {
                    return;
                }
                if (standardNames.contains(translation)) {
                    components.remove("minecraft:custom_name");
                    components.setString("minecraft:item_name", customName);
                }
            }
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType components = data.getMap("components");
                if (components == null) {
                    return null;
                }
                final String id = data.getString("id");
                if (id == null) {
                    return null;
                }
                final String s = id;
                switch (s) {
                    case "minecraft:white_banner": {
                        convertName(components, V3825.BANNER_NAMES);
                        break;
                    }
                    case "minecraft:filled_map": {
                        convertName(components, V3825.MAP_NAMES);
                        break;
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:banner", new DataConverter<MapType, MapType>(3825) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String customName = data.getString("CustomName");
                if (customName == null || !"block.minecraft.ominous_banner".equals(ComponentUtils.retrieveTranslationString(customName))) {
                    return null;
                }
                data.remove("CustomName");
                final MapType components = data.getOrCreateMap("components");
                components.setString("minecraft:item_name", customName);
                components.setMap("minecraft:hide_additional_tooltip", components.getTypeUtil().createEmptyMap());
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addWalker(3825, "minecraft:trial_spawner", (data, fromVersion, toVersion) -> {
            final MapType normalConfig = data.getMap("normal_config");
            if (normalConfig != null) {
                WalkerUtils.convertListPath(MCTypeRegistry.ENTITY, normalConfig, "spawn_potentials", "data", "entity", fromVersion, toVersion);
            }
            final MapType ominousConfig = data.getMap("ominous_config");
            if (ominousConfig != null) {
                WalkerUtils.convertListPath(MCTypeRegistry.ENTITY, ominousConfig, "spawn_potentials", "data", "entity", fromVersion, toVersion);
            }
            WalkerUtils.convert(MCTypeRegistry.ENTITY, data.getMap("spawn_data"), "entity", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:trial_spawner", new DataConverter<MapType, MapType>(3825) {
            private static final String[] NORMAL_CONFIG_KEYS;
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType normalConfig = data.getTypeUtil().createEmptyMap();
                for (final String normalKey : V3825$3.NORMAL_CONFIG_KEYS) {
                    final Object normalValue = data.getGeneric(normalKey);
                    if (normalValue != null) {
                        data.remove(normalKey);
                        normalConfig.setGeneric(normalKey, normalValue);
                    }
                }
                if (!normalConfig.isEmpty()) {
                    data.setMap("normal_config", normalConfig);
                }
                return null;
            }
            
            static {
                NORMAL_CONFIG_KEYS = new String[] { "spawn_range", "total_mobs", "simultaneous_mobs", "total_mobs_added_per_player", "simultaneous_mobs_added_per_player", "ticks_between_spawn", "spawn_potentials", "loot_tables_to_eject", "items_to_drop_when_ominous" };
            }
        });
        MCTypeRegistry.ENTITY.addWalker(3825, "minecraft:ominous_item_spawner", new DataWalkerItems(new String[] { "item" }));
    }
    
    private V3825() {
    }
    
    static {
        BANNER_NAMES = new HashSet<String>(Arrays.asList("block.minecraft.ominous_banner"));
        MAP_NAMES = new HashSet<String>(Arrays.asList("filled_map.buried_treasure", "filled_map.explorer_jungle", "filled_map.explorer_swamp", "filled_map.mansion", "filled_map.monument", "filled_map.trial_chambers", "filled_map.village_desert", "filled_map.village_plains", "filled_map.village_savanna", "filled_map.village_snowy", "filled_map.village_taiga"));
    }
}
