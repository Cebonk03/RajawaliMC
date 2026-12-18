// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.protobuf;

@CheckReturnValue
final class MapFieldSchemas
{
    private static final MapFieldSchema FULL_SCHEMA;
    private static final MapFieldSchema LITE_SCHEMA;
    
    static MapFieldSchema full() {
        return MapFieldSchemas.FULL_SCHEMA;
    }
    
    static MapFieldSchema lite() {
        return MapFieldSchemas.LITE_SCHEMA;
    }
    
    private static MapFieldSchema loadSchemaForFullRuntime() {
        if (Protobuf.assumeLiteRuntime) {
            return null;
        }
        try {
            final Class<?> clazz = Class.forName("me.lucko.spark.paper.lib.protobuf.MapFieldSchemaFull");
            return (MapFieldSchema)clazz.getDeclaredConstructor((Class<?>[])new Class[0]).newInstance(new Object[0]);
        }
        catch (final Exception e) {
            return null;
        }
    }
    
    private MapFieldSchemas() {
    }
    
    static {
        FULL_SCHEMA = loadSchemaForFullRuntime();
        LITE_SCHEMA = new MapFieldSchemaLite();
    }
}
