/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.minecraft.util.GsonHelper;

public final class ComponentUtils {
    public static final String EMPTY = ComponentUtils.createPlainTextComponent("");
    private static transient /* synthetic */ String HOHrduKXxB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static String createPlainTextComponent(String text) {
        JsonObject ret = new JsonObject();
        ret.addProperty("text", text);
        return GsonHelper.toStableString(ret);
    }

    public static String createTranslatableComponent(String key) {
        JsonObject ret = new JsonObject();
        ret.addProperty("translate", key);
        return GsonHelper.toStableString(ret);
    }

    public static String retrieveTranslationString(String possibleJson) {
        if (possibleJson == null) {
            return null;
        }
        try {
            JsonObject object;
            JsonElement translation;
            JsonElement element = JsonParser.parseString(possibleJson);
            if (element instanceof JsonObject && (translation = (object = (JsonObject)element).get("translate")) instanceof JsonPrimitive) {
                JsonPrimitive primitive = (JsonPrimitive)translation;
                return primitive.getAsString();
            }
            return null;
        }
        catch (Exception ex) {
            return null;
        }
    }

    public static String convertFromLenient(String input) {
        if (input == null) {
            return input;
        }
        if (input.isEmpty() || input.equals("null")) {
            return EMPTY;
        }
        char firstCharacter = input.charAt(0);
        char lastCharacter = input.charAt(input.length() - 1);
        if (firstCharacter == '\"' && lastCharacter == '\"' || firstCharacter == '{' && lastCharacter == '}' || firstCharacter == '[' && lastCharacter == ']') {
            try {
                JsonElement json = JsonParser.parseString(input);
                if (json.isJsonPrimitive()) {
                    return ComponentUtils.createPlainTextComponent(json.getAsString());
                }
                return GsonHelper.toStableString(json);
            }
            catch (JsonParseException jsonParseException) {
                // empty catch block
            }
        }
        return ComponentUtils.createPlainTextComponent(input);
    }

    public static boolean isValidJson(String input) {
        try {
            JsonParser.parseString(input);
            return true;
        }
        catch (JsonParseException ex) {
            return false;
        }
    }

    private ComponentUtils() {
    }
}

