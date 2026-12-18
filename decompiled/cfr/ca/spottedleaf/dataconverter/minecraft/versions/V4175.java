/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.TypeUtil;

public final class V4175 {
    private static final int VERSION = 4175;
    private static transient /* synthetic */ String CulPAaDPpB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.DATA_COMPONENTS.addStructureConverter(new DataConverter<MapType, MapType>(4175){
            private static transient /* synthetic */ String PtFaSqXVPS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                RenameHelper.renameSingle(data.getMap("minecraft:equippable"), "model", "asset_id");
                Number modelData = data.getNumber("minecraft:custom_model_data");
                if (modelData != null) {
                    TypeUtil<?> typeUtil = data.getTypeUtil();
                    MapType newModelData = typeUtil.createEmptyMap();
                    data.setMap("minecraft:custom_model_data", newModelData);
                    ListType floats = typeUtil.createEmptyList();
                    newModelData.setList("floats", floats);
                    floats.addFloat(modelData.floatValue());
                }
                return null;
            }
        });
    }

    private V4175() {
    }
}

