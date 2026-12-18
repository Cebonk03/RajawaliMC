// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.locale;

import com.mojang.logging.LogUtils;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableList;
import java.util.function.Function;
import java.util.List;
import java.util.Iterator;
import net.minecraft.util.GsonHelper;
import com.google.gson.JsonElement;
import java.io.Reader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import com.google.gson.JsonObject;
import java.io.InputStream;
import java.io.IOException;
import com.google.gson.JsonParseException;
import java.util.function.BiConsumer;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.network.chat.Style;
import java.util.Optional;
import net.minecraft.util.StringDecomposer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.FormattedText;
import java.util.Map;
import java.util.Objects;
import java.util.HashMap;
import java.util.regex.Pattern;
import com.google.gson.Gson;
import org.slf4j.Logger;

public abstract class Language
{
    private static final Logger LOGGER;
    private static final Gson GSON;
    private static final Pattern UNSUPPORTED_FORMAT_PATTERN;
    public static final String DEFAULT = "en_us";
    private static volatile Language instance;
    
    private static Language loadDefault() {
        final DeprecatedTranslationsInfo deprecatedTranslationsInfo = DeprecatedTranslationsInfo.loadFromDefaultResource();
        final HashMap obj;
        final Map<String, String> map = obj = new HashMap();
        Objects.requireNonNull(obj);
        final BiConsumer<String, String> biConsumer = (BiConsumer<String, String>)obj::put;
        parseTranslations(biConsumer, "/assets/minecraft/lang/en_us.json");
        deprecatedTranslationsInfo.applyToMap(map);
        final Map<String, String> map2 = Map.copyOf((Map<? extends String, ? extends String>)map);
        return new Language() {
            @Override
            public String getOrDefault(final String key, final String defaultValue) {
                return map2.getOrDefault(key, defaultValue);
            }
            
            @Override
            public boolean has(final String id) {
                return map2.containsKey(id);
            }
            
            @Override
            public boolean isDefaultRightToLeft() {
                return false;
            }
            
            @Override
            public FormattedCharSequence getVisualOrder(final FormattedText text) {
                return sink -> text.visit((style, content) -> StringDecomposer.iterateFormatted(content, style, sink) ? Optional.empty() : FormattedText.STOP_ITERATION, Style.EMPTY).isPresent();
            }
        };
    }
    
    private static void parseTranslations(final BiConsumer<String, String> output, final String languagePath) {
        try (final InputStream resourceAsStream = Language.class.getResourceAsStream(languagePath)) {
            loadFromJson(resourceAsStream, output);
        }
        catch (final JsonParseException | IOException var7) {
            Language.LOGGER.error("Couldn't read strings from {}", languagePath, var7);
        }
    }
    
    public static void loadFromJson(final InputStream stream, final BiConsumer<String, String> output) {
        final JsonObject jsonObject = Language.GSON.fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), JsonObject.class);
        for (final Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            final String string = Language.UNSUPPORTED_FORMAT_PATTERN.matcher(GsonHelper.convertToString(entry.getValue(), entry.getKey())).replaceAll("%$1s");
            output.accept(entry.getKey(), string);
        }
    }
    
    public static Language getInstance() {
        return Language.instance;
    }
    
    public static void inject(final Language instance) {
        Language.instance = instance;
    }
    
    public String getOrDefault(final String id) {
        return this.getOrDefault(id, id);
    }
    
    public abstract String getOrDefault(final String p0, final String p1);
    
    public abstract boolean has(final String p0);
    
    public abstract boolean isDefaultRightToLeft();
    
    public abstract FormattedCharSequence getVisualOrder(final FormattedText p0);
    
    public List<FormattedCharSequence> getVisualOrder(final List<FormattedText> text) {
        return text.stream().map((Function<? super Object, ?>)this::getVisualOrder).collect((Collector<? super Object, ?, List<FormattedCharSequence>>)ImmutableList.toImmutableList());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        GSON = new Gson();
        UNSUPPORTED_FORMAT_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d.]*[df]");
        Language.instance = loadDefault();
    }
}
