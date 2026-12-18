// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import java.util.Set;
import ca.spottedleaf.dataconverter.minecraft.converters.leveldat.ConverterRemoveFeatureFlag;
import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4424
{
    private static final int VERSION = 4424;
    
    public static void register() {
        MCTypeRegistry.LIGHTWEIGHT_LEVEL.addStructureConverter(new ConverterRemoveFeatureFlag(4424, new HashSet<String>(Arrays.asList("minecraft:locator_bar"))));
        final DataConverter<MapType, MapType> locatorBarConverter = new DataConverter<MapType, MapType>(4424) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType locatorBarIcon = data.getMap("locator_bar_icon");
                if (locatorBarIcon == null) {
                    return null;
                }
                locatorBarIcon.setString("style", "minecraft:default");
                return null;
            }
        };
        MCTypeRegistry.ENTITY.addStructureConverter(locatorBarConverter);
        MCTypeRegistry.PLAYER.addStructureConverter(locatorBarConverter);
    }
    
    private V4424() {
    }
}
