// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import java.util.Objects;
import java.util.Map;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3566
{
    private static final int VERSION = 3566;
    
    public static void register() {
        MCTypeRegistry.SAVED_DATA_SCOREBOARD.addStructureConverter(new DataConverter<MapType, MapType>(3566) {
            private static final Map<String, String> SLOT_RENAMES;
            
            @Override
            public MapType convert(final MapType root, final long sourceVersion, final long toVersion) {
                final MapType data = root.getMap("data");
                if (data == null) {
                    return null;
                }
                final MapType map = data.getMap("DisplaySlots");
                final Map<String, String> slot_RENAMES = V3566$1.SLOT_RENAMES;
                Objects.requireNonNull(slot_RENAMES);
                RenameHelper.renameKeys(map, (Function<String, String>)slot_RENAMES::get);
                return null;
            }
            
            static {
                SLOT_RENAMES = new HashMap<String, String>(ImmutableMap.builder().put("slot_0", "list").put("slot_1", "sidebar").put("slot_2", "below_name").put("slot_3", "sidebar.team.black").put("slot_4", "sidebar.team.dark_blue").put("slot_5", "sidebar.team.dark_green").put("slot_6", "sidebar.team.dark_aqua").put("slot_7", "sidebar.team.dark_red").put("slot_8", "sidebar.team.dark_purple").put("slot_9", "sidebar.team.gold").put("slot_10", "sidebar.team.gray").put("slot_11", "sidebar.team.dark_gray").put("slot_12", "sidebar.team.blue").put("slot_13", "sidebar.team.green").put("slot_14", "sidebar.team.aqua").put("slot_15", "sidebar.team.red").put("slot_16", "sidebar.team.light_purple").put("slot_17", "sidebar.team.yellow").put("slot_18", "sidebar.team.white").build());
            }
        });
    }
    
    private V3566() {
    }
}
