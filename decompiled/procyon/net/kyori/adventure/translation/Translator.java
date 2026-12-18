// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.translation;

import net.kyori.adventure.text.TranslatableComponent;
import java.text.MessageFormat;
import net.kyori.adventure.text.Component;
import java.util.Objects;
import net.kyori.adventure.util.TriState;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;

public interface Translator
{
    @Nullable
    default Locale parseLocale(@NotNull final String string) {
        final String[] segments = string.split("_", 3);
        final int length = segments.length;
        if (length == 1) {
            return new Locale(string);
        }
        if (length == 2) {
            return new Locale(segments[0], segments[1]);
        }
        if (length == 3) {
            return new Locale(segments[0], segments[1], segments[2]);
        }
        return null;
    }
    
    @NotNull
    Key name();
    
    @NotNull
    default TriState hasAnyTranslations() {
        return TriState.NOT_SET;
    }
    
    default boolean canTranslate(@NotNull final String key, @NotNull final Locale locale) {
        final Component translatedValue = this.translate(Component.translatable(Objects.requireNonNull(key, "key")), Objects.requireNonNull(locale, "locale"));
        return translatedValue != null || this.translate(key, locale) != null;
    }
    
    @Nullable
    MessageFormat translate(@NotNull final String key, @NotNull final Locale locale);
    
    @Nullable
    default Component translate(@NotNull final TranslatableComponent component, @NotNull final Locale locale) {
        return null;
    }
}
