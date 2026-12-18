/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V109 {
    private static final int VERSION = 109;
    private static transient /* synthetic */ String LyYpvYKKBB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(109){
            private static transient /* synthetic */ String lZOxygDAYo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                float newHealth;
                Number healF = data.getNumber("HealF");
                Number heal = data.getNumber("Health");
                if (healF != null) {
                    data.remove("HealF");
                    newHealth = healF.floatValue();
                } else {
                    if (heal == null) {
                        return null;
                    }
                    newHealth = heal.floatValue();
                }
                data.setFloat("Health", newHealth);
                return null;
            }
        });
    }

    private V109() {
    }
}

