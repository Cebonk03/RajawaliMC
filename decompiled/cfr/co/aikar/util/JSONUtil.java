/*
 * Decompiled with CFR 0.152.
 */
package co.aikar.util;

import com.google.common.base.Function;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true)
public final class JSONUtil {
    private static transient /* synthetic */ String gePoIZlCrl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private JSONUtil() {
    }

    @NotNull
    public static JSONPair pair(@NotNull String key, @Nullable Object obj) {
        return new JSONPair(key, obj);
    }

    @NotNull
    public static JSONPair pair(long key, @Nullable Object obj) {
        return new JSONPair(String.valueOf(key), obj);
    }

    @NotNull
    public static Map<String, Object> createObject(JSONPair ... data) {
        return JSONUtil.appendObjectData(new LinkedHashMap(), data);
    }

    @NotNull
    public static Map<String, Object> appendObjectData(@NotNull Map parent, JSONPair ... data) {
        for (JSONPair JSONPair2 : data) {
            parent.put(JSONPair2.key, JSONPair2.val);
        }
        return parent;
    }

    @NotNull
    public static List toArray(Object ... data) {
        return Lists.newArrayList(data);
    }

    @NotNull
    public static <E> List toArrayMapper(@NotNull E[] collection, @NotNull Function<E, Object> mapper) {
        return JSONUtil.toArrayMapper(Lists.newArrayList(collection), mapper);
    }

    @NotNull
    public static <E> List toArrayMapper(@NotNull Iterable<E> collection, @NotNull Function<E, Object> mapper) {
        ArrayList<Object> array = Lists.newArrayList();
        for (E e : collection) {
            Object object = mapper.apply(e);
            if (object == null) continue;
            array.add(object);
        }
        return array;
    }

    @NotNull
    public static <E> Map toObjectMapper(@NotNull E[] collection, @NotNull Function<E, JSONPair> mapper) {
        return JSONUtil.toObjectMapper(Lists.newArrayList(collection), mapper);
    }

    @NotNull
    public static <E> Map toObjectMapper(@NotNull Iterable<E> collection, @NotNull Function<E, JSONPair> mapper) {
        LinkedHashMap<String, Object> object = Maps.newLinkedHashMap();
        for (E e : collection) {
            JSONPair JSONPair2 = mapper.apply(e);
            if (JSONPair2 == null) continue;
            object.put(JSONPair2.key, JSONPair2.val);
        }
        return object;
    }

    public static class JSONPair {
        final String key;
        final Object val;
        private static transient /* synthetic */ String acuSxwGAyc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        JSONPair(@NotNull String key, @NotNull Object val) {
            this.key = key;
            this.val = val;
        }
    }
}

