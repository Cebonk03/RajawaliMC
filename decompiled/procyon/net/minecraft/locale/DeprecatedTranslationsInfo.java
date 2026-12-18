// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.locale;

import com.mojang.logging.LogUtils;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.io.Reader;
import net.minecraft.util.StrictJsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;
import java.util.Map;
import java.util.List;

record DeprecatedTranslationsInfo(List<String> removed, Map<String, String> renamed) {
    private static final Logger LOGGER;
    public static final DeprecatedTranslationsInfo EMPTY;
    public static final Codec<DeprecatedTranslationsInfo> CODEC;
    
    public static DeprecatedTranslationsInfo loadFromJson(final InputStream inputStream) {
        final JsonElement jsonElement = StrictJsonParser.parse(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        return DeprecatedTranslationsInfo.CODEC.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(string -> new IllegalStateException("Failed to parse deprecated language data: " + string));
    }
    
    public static DeprecatedTranslationsInfo loadFromResource(final String name) {
        try (final InputStream resourceAsStream = Language.class.getResourceAsStream(name)) {
            return (resourceAsStream != null) ? loadFromJson(resourceAsStream) : DeprecatedTranslationsInfo.EMPTY;
        }
        catch (final Exception var6) {
            DeprecatedTranslationsInfo.LOGGER.error("Failed to read {}", name, var6);
            return DeprecatedTranslationsInfo.EMPTY;
        }
    }
    
    public static DeprecatedTranslationsInfo loadFromDefaultResource() {
        return loadFromResource("/assets/minecraft/lang/deprecated.json");
    }
    
    public void applyToMap(final Map<String, String> translations) {
        for (final String string : this.removed) {
            translations.remove(string);
        }
        this.renamed.forEach((string1, string2) -> {
            final String string3 = translations.remove(string1);
            if (string3 == null) {
                DeprecatedTranslationsInfo.LOGGER.warn("Missing translation key for rename: {}", string1);
                translations.remove(string2);
            }
            else {
                translations.put(string2, string3);
            }
        });
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        EMPTY = new DeprecatedTranslationsInfo(List.of(), Map.of());
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.listOf().fieldOf("removed").forGetter(DeprecatedTranslationsInfo::removed), Codec.unboundedMap(Codec.STRING, Codec.STRING).fieldOf("renamed").forGetter(DeprecatedTranslationsInfo::renamed)).apply(instance, DeprecatedTranslationsInfo::new));
    }
}
