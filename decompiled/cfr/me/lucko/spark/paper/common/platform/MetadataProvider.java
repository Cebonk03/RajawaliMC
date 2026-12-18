/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.platform;

import com.google.gson.JsonElement;
import java.util.LinkedHashMap;
import java.util.Map;

@FunctionalInterface
public interface MetadataProvider {
    public Map<String, JsonElement> get();

    default public Map<String, String> export() {
        LinkedHashMap<String, String> map = new LinkedHashMap<String, String>();
        this.get().forEach((key, value) -> map.put((String)key, value.toString()));
        return map;
    }
}

