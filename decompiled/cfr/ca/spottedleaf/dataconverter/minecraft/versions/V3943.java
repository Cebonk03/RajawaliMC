/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3943 {
    private static final int VERSION = 3943;
    private static transient /* synthetic */ String WWhJOiABur = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(3943){
            private static transient /* synthetic */ String KIxzPseOze = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                int newRange;
                String oldRange = data.getString("menuBackgroundBlurriness", "0.5");
                try {
                    newRange = (int)Math.round(Double.parseDouble(oldRange) * 10.0);
                }
                catch (NumberFormatException ex) {
                    newRange = 5;
                }
                data.setString("menuBackgroundBlurriness", Integer.toString(newRange));
                return null;
            }
        });
    }

    private V3943() {
    }
}

