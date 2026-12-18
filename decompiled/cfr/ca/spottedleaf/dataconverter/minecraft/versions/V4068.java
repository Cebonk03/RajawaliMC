/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import com.google.common.escape.Escaper;
import com.google.common.escape.Escapers;

public final class V4068 {
    public static final Escaper ESCAPER = Escapers.builder().addEscape('\"', "\\\"").addEscape('\\', "\\\\").build();
    private static final int VERSION = 4068;
    private static transient /* synthetic */ String xYybMcEfXa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static void convertLock(MapType root, String srcPath, String dstPath) {
        String lock;
        if (root == null) {
            return;
        }
        Object lockGeneric = root.getGeneric(srcPath);
        if (lockGeneric == null) {
            return;
        }
        TypeUtil<?> typeUtil = root.getTypeUtil();
        root.remove(srcPath);
        if (lockGeneric instanceof String && !(lock = (String)lockGeneric).isEmpty()) {
            MapType newLock = typeUtil.createEmptyMap();
            root.setMap(dstPath, newLock);
            MapType lockComponents = typeUtil.createEmptyMap();
            newLock.setMap("components", lockComponents);
            lockComponents.setString("minecraft:custom_name", ESCAPER.escape(lock));
        }
    }

    public static void register() {
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(4068){
            private static transient /* synthetic */ String PuMGUCTwWn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType components = data.getMap("components");
                if (components == null) {
                    return null;
                }
                V4068.convertLock(components, "minecraft:lock", "minecraft:lock");
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(4068){
            private static transient /* synthetic */ String rBdJYHDQHP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V4068.convertLock(data, "Lock", "lock");
                return null;
            }
        });
    }

    private V4068() {
    }
}

