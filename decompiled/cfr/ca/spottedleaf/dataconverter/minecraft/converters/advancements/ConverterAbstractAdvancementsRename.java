/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.converters.advancements;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.function.Function;

public final class ConverterAbstractAdvancementsRename {
    private static transient /* synthetic */ String MLNSsHkjAW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConverterAbstractAdvancementsRename() {
    }

    public static void register(int version, Function<String, String> renamer) {
        ConverterAbstractAdvancementsRename.register(version, 0, renamer);
    }

    public static void register(int version, int subVersion, final Function<String, String> renamer) {
        MCTypeRegistry.ADVANCEMENTS.addStructureConverter(new DataConverter<MapType, MapType>(version, subVersion){
            private static transient /* synthetic */ String qUsuMLPpUr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                RenameHelper.renameKeys(data, renamer);
                return null;
            }
        });
    }
}

