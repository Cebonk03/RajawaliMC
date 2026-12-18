// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix;

import java.util.Optional;
import net.minecraft.util.StrictJsonParser;
import com.google.gson.JsonParseException;
import net.minecraft.util.LenientJsonParser;
import com.google.gson.JsonElement;
import net.minecraft.util.GsonHelper;
import com.google.gson.JsonObject;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;

public class LegacyComponentDataFixUtils
{
    private static final String EMPTY_CONTENTS;
    
    public static <T> Dynamic<T> createPlainTextComponent(final DynamicOps<T> ops, final String data) {
        final String string = createTextComponentJson(data);
        return new Dynamic<T>(ops, ops.createString(string));
    }
    
    public static <T> Dynamic<T> createEmptyComponent(final DynamicOps<T> ops) {
        return new Dynamic<T>(ops, ops.createString(LegacyComponentDataFixUtils.EMPTY_CONTENTS));
    }
    
    public static String createTextComponentJson(final String json) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("text", json);
        return GsonHelper.toStableString(jsonObject);
    }
    
    public static String createTranslatableComponentJson(final String json) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("translate", json);
        return GsonHelper.toStableString(jsonObject);
    }
    
    public static <T> Dynamic<T> createTranslatableComponent(final DynamicOps<T> ops, final String data) {
        final String string = createTranslatableComponentJson(data);
        return new Dynamic<T>(ops, ops.createString(string));
    }
    
    public static String rewriteFromLenient(final String data) {
        if (!data.isEmpty() && !data.equals("null")) {
            final char c = data.charAt(0);
            final char c2 = data.charAt(data.length() - 1);
            if ((c != '\"' || c2 != '\"') && (c != '{' || c2 != '}')) {
                if (c != '[' || c2 != ']') {
                    return createTextComponentJson(data);
                }
            }
            try {
                final JsonElement jsonElement = LenientJsonParser.parse(data);
                if (jsonElement.isJsonPrimitive()) {
                    return createTextComponentJson(jsonElement.getAsString());
                }
                return GsonHelper.toStableString(jsonElement);
            }
            catch (final JsonParseException ex) {}
            return createTextComponentJson(data);
        }
        return LegacyComponentDataFixUtils.EMPTY_CONTENTS;
    }
    
    public static boolean isStrictlyValidJson(final Dynamic<?> dynamic) {
        return dynamic.asString().result().filter(data -> {
            try {
                StrictJsonParser.parse(data);
                return true;
            }
            catch (final JsonParseException var2) {
                return false;
            }
        }).isPresent();
    }
    
    public static Optional<String> extractTranslationString(final String data) {
        try {
            final JsonElement jsonElement = LenientJsonParser.parse(data);
            if (jsonElement.isJsonObject()) {
                final JsonObject asJsonObject = jsonElement.getAsJsonObject();
                final JsonElement jsonElement2 = asJsonObject.get("translate");
                if (jsonElement2 != null && jsonElement2.isJsonPrimitive()) {
                    return Optional.of(jsonElement2.getAsString());
                }
            }
        }
        catch (final JsonParseException ex) {}
        return Optional.empty();
    }
    
    static {
        EMPTY_CONTENTS = createTextComponentJson("");
    }
}
