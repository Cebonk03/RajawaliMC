// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;

public enum JsonRPCErrors
{
    PARSE_ERROR(-32700, "Parse error"), 
    INVALID_REQUEST(-32600, "Invalid Request"), 
    METHOD_NOT_FOUND(-32601, "Method not found"), 
    INVALID_PARAMS(-32602, "Invalid params"), 
    INTERNAL_ERROR(-32603, "Internal error");
    
    private final int errorCode;
    private final String message;
    
    private JsonRPCErrors(final int errorCode, final String message) {
        this.errorCode = errorCode;
        this.message = message;
    }
    
    public JsonObject createWithUnknownId(final String data) {
        return JsonRPCUtils.createError(JsonNull.INSTANCE, this.message, this.errorCode, data);
    }
    
    public JsonObject createWithoutData(final JsonElement requestId) {
        return JsonRPCUtils.createError(requestId, this.message, this.errorCode, null);
    }
    
    public JsonObject create(final JsonElement requestId, final String data) {
        return JsonRPCUtils.createError(requestId, this.message, this.errorCode, data);
    }
}
