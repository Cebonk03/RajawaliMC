// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.util;

import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;
import net.minecraft.util.GsonHelper;
import com.google.gson.JsonObject;

public final class ComponentUtils
{
    public static final String EMPTY;
    
    public static String createPlainTextComponent(final String text) {
        final JsonObject ret = new JsonObject();
        ret.addProperty("text", text);
        return GsonHelper.toStableString(ret);
    }
    
    public static String createTranslatableComponent(final String key) {
        final JsonObject ret = new JsonObject();
        ret.addProperty("translate", key);
        return GsonHelper.toStableString(ret);
    }
    
    public static String retrieveTranslationString(final String possibleJson) {
        if (possibleJson == null) {
            return null;
        }
        try {
            final JsonElement element = JsonParser.parseString(possibleJson);
            if (element instanceof final JsonObject object) {
                final JsonElement translation = object.get("translate");
                if (translation instanceof final JsonPrimitive primitive) {
                    return primitive.getAsString();
                }
            }
            return null;
        }
        catch (final Exception ex) {
            return null;
        }
    }
    
    public static String convertFromLenient(final String input) {
        if (input == null) {
            return input;
        }
        if (input.isEmpty() || input.equals("null")) {
            return ComponentUtils.EMPTY;
        }
        final char firstCharacter = input.charAt(0);
        final char lastCharacter = input.charAt(input.length() - 1);
        if ((firstCharacter != '\"' || lastCharacter != '\"') && (firstCharacter != '{' || lastCharacter != '}')) {
            if (firstCharacter != '[' || lastCharacter != ']') {
                return createPlainTextComponent(input);
            }
        }
        try {
            final JsonElement json = JsonParser.parseString(input);
            if (json.isJsonPrimitive()) {
                return createPlainTextComponent(json.getAsString());
            }
            return GsonHelper.toStableString(json);
        }
        catch (final JsonParseException ex) {}
        return createPlainTextComponent(input);
    }
    
    public static boolean isValidJson(final String input) {
        try {
            JsonParser.parseString(input);
            return true;
        }
        catch (final JsonParseException ex) {
            return false;
        }
    }
    
    private ComponentUtils() {
    }
    
    static {
        EMPTY = createPlainTextComponent("");
    }
}
