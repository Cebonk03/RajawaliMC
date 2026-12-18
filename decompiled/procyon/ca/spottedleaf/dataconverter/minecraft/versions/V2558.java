// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.converters.options.ConverterAbstractOptionsRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V2558
{
    private static final int VERSION = 2558;
    
    public static void register() {
        ConverterAbstractOptionsRename.register(2558, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("key_key.swapHands", "key_key.swapOffhand"))::get);
        MCTypeRegistry.WORLD_GEN_SETTINGS.addStructureConverter(new DataConverter<MapType, MapType>(2558) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                MapType dimensions = data.getMap("dimensions");
                if (dimensions == null) {
                    dimensions = Types.NBT.createEmptyMap();
                    data.setMap("dimensions", dimensions);
                }
                if (dimensions.isEmpty()) {
                    data.setMap("dimensions", V2558.recreateSettings(data));
                }
                return null;
            }
        });
    }
    
    private static MapType recreateSettings(final MapType data) {
        final long seed = data.getLong("seed");
        return V2550.vanillaLevels(seed, V2550.defaultOverworld(seed), false);
    }
    
    private V2558() {
    }
}
