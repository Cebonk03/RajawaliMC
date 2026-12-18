/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4064 {
    private static final int VERSION = 4064;
    private static transient /* synthetic */ String JHAyYDfcEk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(4064){
            private static transient /* synthetic */ String uAJBoDGdfc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType levels;
                MapType components = data.getMap("components");
                if (components == null) {
                    return null;
                }
                if (components.hasKey("minecraft:fire_resistant")) {
                    components.remove("minecraft:fire_resistant");
                    MapType damageResistant = components.getTypeUtil().createEmptyMap();
                    components.setMap("minecraft:damage_resistant", damageResistant);
                    damageResistant.setString("types", "#minecraft:is_fire");
                }
                if (components.hasKey("minecraft:enchantments") && (levels = components.getMap("minecraft:enchantments").getMap("levels")) != null && levels.hasKey("glow:glow")) {
                    levels.remove("glow:glow");
                    components.setByte("minecraft:enchantment_glint_override", (byte)1);
                }
                return null;
            }
        });
    }

    private V4064() {
    }
}

