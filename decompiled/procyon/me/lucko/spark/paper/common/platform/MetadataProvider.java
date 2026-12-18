// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.platform;

import java.util.LinkedHashMap;
import com.google.gson.JsonElement;
import java.util.Map;

@FunctionalInterface
public interface MetadataProvider
{
    Map<String, JsonElement> get();
    
    default Map<String, String> export() {
        final Map<String, String> map = new LinkedHashMap<String, String>();
        this.get().forEach((key, value) -> map.put(key, value.toString()));
        return map;
    }
}
