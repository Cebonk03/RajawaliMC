// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc;

import net.minecraft.util.GsonHelper;
import java.util.Iterator;
import com.google.gson.JsonArray;
import java.util.List;
import net.minecraft.resources.Identifier;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;

public class JsonRPCUtils
{
    public static final String JSON_RPC_VERSION = "2.0";
    public static final String OPEN_RPC_VERSION = "1.3.2";
    
    public static JsonObject createSuccessResult(final JsonElement requestId, final JsonElement result) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("jsonrpc", "2.0");
        jsonObject.add("id", requestId);
        jsonObject.add("result", result);
        return jsonObject;
    }
    
    public static JsonObject createRequest(final Integer requestId, final Identifier method, final List<JsonElement> params) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("jsonrpc", "2.0");
        if (requestId != null) {
            jsonObject.addProperty("id", requestId);
        }
        jsonObject.addProperty("method", method.toString());
        if (!params.isEmpty()) {
            final JsonArray jsonArray = new JsonArray(params.size());
            for (final JsonElement jsonElement : params) {
                jsonArray.add(jsonElement);
            }
            jsonObject.add("params", jsonArray);
        }
        return jsonObject;
    }
    
    public static JsonObject createError(final JsonElement requestId, final String message, final int code, final String data) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("jsonrpc", "2.0");
        jsonObject.add("id", requestId);
        final JsonObject jsonObject2 = new JsonObject();
        jsonObject2.addProperty("code", code);
        jsonObject2.addProperty("message", message);
        if (data != null && !data.isBlank()) {
            jsonObject2.addProperty("data", data);
        }
        jsonObject.add("error", jsonObject2);
        return jsonObject;
    }
    
    public static JsonElement getRequestId(final JsonObject json) {
        return json.get("id");
    }
    
    public static String getMethodName(final JsonObject json) {
        return GsonHelper.getAsString(json, "method", null);
    }
    
    public static JsonElement getParams(final JsonObject json) {
        return json.get("params");
    }
    
    public static JsonElement getResult(final JsonObject json) {
        return json.get("result");
    }
    
    public static JsonObject getError(final JsonObject json) {
        return GsonHelper.getAsJsonObject(json, "error", null);
    }
}
