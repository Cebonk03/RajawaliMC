// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.internal.properties;

import net.kyori.adventure.util.PlatformAPI;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class AdventureProperties
{
    public static final Property<Boolean> DEBUG;
    public static final Property<String> DEFAULT_TRANSLATION_LOCALE;
    public static final Property<Boolean> SERVICE_LOAD_FAILURES_ARE_FATAL;
    public static final Property<Boolean> TEXT_WARN_WHEN_LEGACY_FORMATTING_DETECTED;
    public static final Property<Integer> DEFAULT_FLATTENER_NESTING_LIMIT;
    
    private AdventureProperties() {
    }
    
    @NotNull
    public static <T> Property<T> property(@NotNull final String name, @NotNull final Function<String, T> parser, @Nullable final T defaultValue) {
        return property(name, parser, defaultValue, true);
    }
    
    @NotNull
    public static <T> Property<T> property(@NotNull final String name, @NotNull final Function<String, T> parser, @Nullable final T defaultValue, final boolean allowProviderDefaultOverride) {
        return AdventurePropertiesImpl.property(name, parser, defaultValue, allowProviderDefaultOverride);
    }
    
    static {
        DEBUG = property("debug", Boolean::parseBoolean, false);
        DEFAULT_TRANSLATION_LOCALE = property("defaultTranslationLocale", Function.identity(), null);
        SERVICE_LOAD_FAILURES_ARE_FATAL = property("serviceLoadFailuresAreFatal", Boolean::parseBoolean, Boolean.TRUE, false);
        TEXT_WARN_WHEN_LEGACY_FORMATTING_DETECTED = property("text.warnWhenLegacyFormattingDetected", Boolean::parseBoolean, Boolean.FALSE);
        DEFAULT_FLATTENER_NESTING_LIMIT = property("defaultFlattenerNestingLimit", Integer::parseInt, -1);
    }
    
    @ApiStatus.Internal
    @ApiStatus.NonExtendable
    public interface Property<T>
    {
        @Nullable
        T value();
        
        @NotNull
        default T valueOr(@NotNull final T defaultValue) {
            final T value = this.value();
            return (value == null) ? Objects.requireNonNull(defaultValue, "defaultValue") : value;
        }
    }
    
    @PlatformAPI
    @ApiStatus.Internal
    public interface DefaultOverrideProvider
    {
        @Nullable
         <T> T overrideDefault(@NotNull final Property<T> property, @Nullable final T existingDefault);
    }
}
