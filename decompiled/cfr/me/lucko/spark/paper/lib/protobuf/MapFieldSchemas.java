/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.protobuf;

import me.lucko.spark.paper.lib.protobuf.CheckReturnValue;
import me.lucko.spark.paper.lib.protobuf.MapFieldSchema;
import me.lucko.spark.paper.lib.protobuf.MapFieldSchemaLite;
import me.lucko.spark.paper.lib.protobuf.Protobuf;

@CheckReturnValue
final class MapFieldSchemas {
    private static final MapFieldSchema FULL_SCHEMA = MapFieldSchemas.loadSchemaForFullRuntime();
    private static final MapFieldSchema LITE_SCHEMA = new MapFieldSchemaLite();
    private static transient /* synthetic */ String JqZadLLuhg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    static MapFieldSchema full() {
        return FULL_SCHEMA;
    }

    static MapFieldSchema lite() {
        return LITE_SCHEMA;
    }

    private static MapFieldSchema loadSchemaForFullRuntime() {
        if (Protobuf.assumeLiteRuntime) {
            return null;
        }
        try {
            Class<?> clazz = Class.forName("me.lucko.spark.paper.lib.protobuf.MapFieldSchemaFull");
            return (MapFieldSchema)clazz.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
        }
        catch (Exception e) {
            return null;
        }
    }

    private MapFieldSchemas() {
    }
}

