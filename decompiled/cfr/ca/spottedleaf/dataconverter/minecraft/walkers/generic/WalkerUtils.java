/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.walkers.generic;

import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;

public final class WalkerUtils {
    private static transient /* synthetic */ String BjnFNyycQa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void convert(MCDataType type, MapType data, String path, long fromVersion, long toVersion) {
        MapType replace;
        if (data == null) {
            return;
        }
        MapType map = data.getMap(path);
        if (map != null && (replace = type.convert(map, fromVersion, toVersion)) != null) {
            data.setMap(path, replace);
        }
    }

    public static void convertList(MCDataType type, MapType data, String path, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        ListType list = data.getListUnchecked(path);
        if (list != null) {
            int len = list.size();
            for (int i = 0; i < len; ++i) {
                MapType replace;
                MapType listVal = list.getMap(i, null);
                if (listVal == null || (replace = type.convert(listVal, fromVersion, toVersion)) == null) continue;
                list.setMap(i, replace);
            }
        }
    }

    public static void convertListPath(MCDataType type, MapType data, String listPath, String elementPath, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        ListType list = data.getListUnchecked(listPath);
        if (list != null) {
            int len = list.size();
            for (int i = 0; i < len; ++i) {
                WalkerUtils.convert(type, list.getMap(i, null), elementPath, fromVersion, toVersion);
            }
        }
    }

    public static void convertListPath(MCDataType type, MapType data, String listPath, String elementPath1, String elementPath2, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        ListType list = data.getListUnchecked(listPath);
        if (list != null) {
            int len = list.size();
            for (int i = 0; i < len; ++i) {
                MapType listVal = list.getMap(i, null);
                if (listVal == null) continue;
                WalkerUtils.convert(type, listVal.getMap(elementPath1), elementPath2, fromVersion, toVersion);
            }
        }
    }

    public static void convert(DataType<Object, Object> type, MapType data, String path, long fromVersion, long toVersion) {
        Object converted;
        if (data == null) {
            return;
        }
        Object value = data.getGeneric(path);
        if (value != null && (converted = type.convert(value, fromVersion, toVersion)) != null) {
            data.setGeneric(path, converted);
        }
    }

    public static void convert(DataType<Object, Object> type, ListType data, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        int len = data.size();
        for (int i = 0; i < len; ++i) {
            Object value = data.getGeneric(i);
            Object converted = type.convert(value, fromVersion, toVersion);
            if (converted == null) continue;
            data.setGeneric(i, converted);
        }
    }

    public static void convertList(DataType<Object, Object> type, MapType data, String path, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        ListType list = data.getListUnchecked(path);
        if (list != null) {
            WalkerUtils.convert(type, list, fromVersion, toVersion);
        }
    }

    public static void convertListPath(DataType<Object, Object> type, MapType data, String listPath, String elementPath, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        ListType list = data.getListUnchecked(listPath);
        if (list != null) {
            int len = list.size();
            for (int i = 0; i < len; ++i) {
                WalkerUtils.convert(type, list.getMap(i, null), elementPath, fromVersion, toVersion);
            }
        }
    }

    public static void convertListPath(DataType<Object, Object> type, MapType data, String listPath, String elementPath1, String elementPath2, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        ListType list = data.getListUnchecked(listPath);
        if (list != null) {
            int len = list.size();
            for (int i = 0; i < len; ++i) {
                MapType listVal = list.getMap(i, null);
                if (listVal == null) continue;
                WalkerUtils.convert(type, listVal.getMap(elementPath1), elementPath2, fromVersion, toVersion);
            }
        }
    }

    public static void convertKeys(DataType<Object, Object> type, MapType data, String path, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        MapType map = data.getMap(path);
        if (map != null) {
            WalkerUtils.convertKeys(type, map, fromVersion, toVersion);
        }
    }

    public static void convertKeys(DataType<Object, Object> type, MapType data, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        RenameHelper.renameKeys(data, input -> (String)type.convert(input, fromVersion, toVersion));
    }

    public static void convertValues(MCDataType type, MapType data, String path, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        WalkerUtils.convertValues(type, data.getMap(path), fromVersion, toVersion);
    }

    public static void convertValues(MCDataType type, MapType data, long fromVersion, long toVersion) {
        if (data == null) {
            return;
        }
        for (String key : data.keys()) {
            MapType replace;
            MapType value = data.getMap(key);
            if (value == null || (replace = type.convert(value, fromVersion, toVersion)) == null) continue;
            data.setMap(key, replace);
        }
    }
}

