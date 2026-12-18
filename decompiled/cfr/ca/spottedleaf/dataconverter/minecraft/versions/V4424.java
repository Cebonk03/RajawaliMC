/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.leveldat.ConverterRemoveFeatureFlag;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.Arrays;
import java.util.HashSet;

public final class V4424 {
    private static final int VERSION = 4424;
    private static transient /* synthetic */ String EgQmShSnZh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.LIGHTWEIGHT_LEVEL.addStructureConverter(new ConverterRemoveFeatureFlag(4424, new HashSet<String>(Arrays.asList("minecraft:locator_bar"))));
        DataConverter<MapType, MapType> locatorBarConverter = new DataConverter<MapType, MapType>(4424){
            private static transient /* synthetic */ String GeJvUhUqrv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType locatorBarIcon = data.getMap("locator_bar_icon");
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

