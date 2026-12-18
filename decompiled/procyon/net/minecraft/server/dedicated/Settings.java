// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dedicated;

import java.util.function.Supplier;
import com.mojang.logging.LogUtils;
import net.minecraft.core.RegistryAccess;
import java.util.Map;
import java.util.Objects;
import java.util.function.UnaryOperator;
import com.google.common.base.MoreObjects;
import java.util.function.IntFunction;
import java.util.function.Function;
import java.io.Writer;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import org.jetbrains.annotations.NotNull;
import java.io.OutputStream;
import java.io.BufferedOutputStream;
import java.nio.charset.CharsetDecoder;
import java.io.InputStream;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.io.Reader;
import java.io.InputStreamReader;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.OpenOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import joptsimple.OptionSet;
import java.util.Properties;
import org.slf4j.Logger;

public abstract class Settings<T extends Settings<T>>
{
    private static final Logger LOGGER;
    public final Properties properties;
    private static final boolean skipComments;
    private OptionSet options;
    
    public Settings(final Properties properties, final OptionSet options) {
        this.options = null;
        this.properties = properties;
        this.options = options;
    }
    
    private String getOverride(final String name, final String value) {
        if (this.options != null && this.options.has(name)) {
            return String.valueOf(this.options.valueOf(name));
        }
        return value;
    }
    
    public static Properties loadFromFile(final Path filePath) {
        if (!Files.exists(filePath, new LinkOption[0])) {
            return new Properties();
        }
        try {
            try {
                Properties var13;
                try (final InputStream inputStream = Files.newInputStream(filePath, new OpenOption[0])) {
                    final CharsetDecoder charsetDecoder = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT);
                    final Properties map = new Properties();
                    map.load(new InputStreamReader(inputStream, charsetDecoder));
                    var13 = map;
                }
                return var13;
            }
            catch (final CharacterCodingException var14) {
                Settings.LOGGER.info("Failed to load properties as UTF-8 from file {}, trying ISO_8859_1", filePath);
                Properties var15;
                try (final Reader bufferedReader = Files.newBufferedReader(filePath, StandardCharsets.ISO_8859_1)) {
                    final Properties map = new Properties();
                    map.load(bufferedReader);
                    var15 = map;
                }
                return var15;
            }
        }
        catch (final IOException var16) {
            Settings.LOGGER.error("Failed to load properties from file: {}", filePath, var16);
            return new Properties();
        }
    }
    
    public void store(final Path filePath) {
        try {
            if (filePath.toFile().exists() && !filePath.toFile().canWrite()) {
                Settings.LOGGER.warn("Can not write to file {}, skipping.", filePath);
                return;
            }
            final OutputStream outputstream = Files.newOutputStream(filePath, new OpenOption[0]);
            final BufferedOutputStream bufferedOutputStream = Settings.skipComments ? new BufferedOutputStream(this, outputstream) {
                private boolean isRightAfterNewline = true;
                private boolean isComment = false;
                
                @Override
                public void write(@NotNull final byte[] b) throws IOException {
                    this.write(b, 0, b.length);
                }
                
                @Override
                public void write(@NotNull final byte[] bbuf, final int off, final int len) throws IOException {
                    int latest_offset = off;
                    for (int index = off; index < off + len; ++index) {
                        final byte c = bbuf[index];
                        final boolean isNewline = c == 10 || c == 13;
                        if (isNewline && this.isComment) {
                            this.isComment = false;
                            latest_offset = index + 1;
                        }
                        if (c == 35 && this.isRightAfterNewline) {
                            this.isComment = true;
                            if (index != latest_offset) {
                                super.write(bbuf, latest_offset, index - latest_offset);
                            }
                        }
                        this.isRightAfterNewline = isNewline;
                    }
                    if (latest_offset < off + len && !this.isComment) {
                        super.write(bbuf, latest_offset, off + len - latest_offset);
                    }
                }
            } : new BufferedOutputStream(outputstream);
            final BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(bufferedOutputStream, StandardCharsets.UTF_8.newEncoder()));
            this.properties.store(bufferedWriter, "Minecraft server properties");
        }
        catch (final IOException var7) {
            Settings.LOGGER.error("Failed to store properties to file: {}", filePath);
        }
    }
    
    private static <V extends Number> Function<String, V> wrapNumberDeserializer(final Function<String, V> parseFunc) {
        return (Function<String, V>)(string -> {
            try {
                return (Number)parseFunc.apply(string);
            }
            catch (final NumberFormatException var3) {
                return null;
            }
        });
    }
    
    protected static <V> Function<String, V> dispatchNumberOrString(final IntFunction<V> byId, final Function<String, V> byName) {
        return (Function<String, V>)(string -> {
            try {
                return byId.apply(Integer.parseInt(string));
            }
            catch (final NumberFormatException var4) {
                return byName.apply(string);
            }
        });
    }
    
    public String getStringRaw(final String key) {
        return this.getOverride(key, this.properties.getProperty(key));
    }
    
    protected <V> V getLegacy(final String key, final Function<String, V> serializer) {
        final String stringRaw = this.getStringRaw(key);
        if (stringRaw == null) {
            return null;
        }
        this.properties.remove(key);
        return serializer.apply(stringRaw);
    }
    
    protected <V> V get(final String key, final Function<String, V> serializer, final Function<V, String> deserializer, final V defaultValue) {
        try {
            return (V)this.get0(key, (Function<String, Object>)serializer, (Function<Object, String>)deserializer, defaultValue);
        }
        catch (final Exception ex) {
            throw new RuntimeException("Could not load invalidly configured property '" + key, (Throwable)ex);
        }
    }
    
    private <V> V get0(final String key, final Function<String, V> serializer, final Function<V, String> deserializer, final V defaultValue) {
        final String stringRaw = this.getStringRaw(key);
        final V object = MoreObjects.firstNonNull((V)((stringRaw != null) ? serializer.apply(stringRaw) : null), defaultValue);
        this.properties.put(key, deserializer.apply(object));
        return object;
    }
    
    protected <V> MutableValue<V> getMutable(final String key, final Function<String, V> serializer, final Function<V, String> deserializer, final V defaultValue) {
        final String stringRaw = this.getStringRaw(key);
        final V object = MoreObjects.firstNonNull((V)((stringRaw != null) ? serializer.apply(stringRaw) : null), defaultValue);
        this.properties.put(key, deserializer.apply(object));
        return new MutableValue<V>(key, object, deserializer);
    }
    
    protected <V> V get(final String key, final Function<String, V> serializer, final UnaryOperator<V> modifier, final Function<V, String> deserializer, final V defaultValue) {
        return this.get(key, string -> {
            final Object object = serializer.apply(string);
            return (object != null) ? modifier.apply(object) : null;
        }, deserializer, defaultValue);
    }
    
    protected <V> V get(final String key, final Function<String, V> mapper, final V value) {
        return this.get(key, mapper, Objects::toString, value);
    }
    
    protected <V> MutableValue<V> getMutable(final String key, final Function<String, V> serializer, final V defaultValue) {
        return this.getMutable(key, serializer, Objects::toString, defaultValue);
    }
    
    protected String get(final String key, final String defaultValue) {
        return this.get(key, Function.identity(), Function.identity(), defaultValue);
    }
    
    protected String getLegacyString(final String key) {
        return this.getLegacy(key, Function.identity());
    }
    
    protected int get(final String key, final int defaultValue) {
        return this.get(key, (Function<String, Integer>)wrapNumberDeserializer((Function<String, V>)Integer::parseInt), defaultValue);
    }
    
    protected MutableValue<Integer> getMutable(final String key, final int defaultValue) {
        return this.getMutable(key, (Function<String, Integer>)wrapNumberDeserializer((Function<String, V>)Integer::parseInt), defaultValue);
    }
    
    protected MutableValue<String> getMutable(final String key, final String defaultValue) {
        return this.getMutable(key, String::new, defaultValue);
    }
    
    protected int get(final String key, final UnaryOperator<Integer> modifier, final int defaultValue) {
        return this.get(key, (Function<String, Integer>)wrapNumberDeserializer((Function<String, V>)Integer::parseInt), modifier, Objects::toString, defaultValue);
    }
    
    protected long get(final String key, final long defaultValue) {
        return this.get(key, (Function<String, Long>)wrapNumberDeserializer((Function<String, V>)Long::parseLong), defaultValue);
    }
    
    protected boolean get(final String key, final boolean defaultValue) {
        return this.get(key, Boolean::valueOf, defaultValue);
    }
    
    protected MutableValue<Boolean> getMutable(final String key, final boolean defaultValue) {
        return this.getMutable(key, Boolean::valueOf, defaultValue);
    }
    
    protected Boolean getLegacyBoolean(final String key) {
        return this.getLegacy(key, Boolean::valueOf);
    }
    
    protected Properties cloneProperties() {
        final Properties map = new Properties();
        map.putAll(this.properties);
        return map;
    }
    
    protected abstract T reload(final RegistryAccess p0, final Properties p1, final OptionSet p2);
    
    static {
        LOGGER = LogUtils.getLogger();
        skipComments = Boolean.getBoolean("Paper.skipServerPropertiesComments");
    }
    
    public class MutableValue<V> implements Supplier<V>
    {
        private final String key;
        private final V value;
        private final Function<V, String> serializer;
        
        MutableValue(final String key, final V value, final Function<V, String> serializer) {
            this.key = key;
            this.value = value;
            this.serializer = serializer;
        }
        
        @Override
        public V get() {
            return this.value;
        }
        
        public T update(final RegistryAccess registryAccess, final V newValue) {
            final Properties map = Settings.this.cloneProperties();
            map.put(this.key, this.serializer.apply(newValue));
            return Settings.this.reload(registryAccess, map, Settings.this.options);
        }
    }
}
