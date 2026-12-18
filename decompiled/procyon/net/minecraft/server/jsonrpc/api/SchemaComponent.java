// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.api;

import java.util.List;
import java.net.URI;

record SchemaComponent<T>(String name, URI ref, Schema<T> schema) {
    public Schema<T> asRef() {
        return Schema.ofRef(this.ref, this.schema.codec());
    }
    
    public Schema<List<T>> asArray() {
        return Schema.arrayOf(this.asRef(), this.schema.codec());
    }
}
