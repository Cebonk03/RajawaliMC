// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text;

import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.examination.Examinable;

@ApiStatus.NonExtendable
public interface TranslationArgument extends TranslationArgumentLike, Examinable
{
    @NotNull
    default TranslationArgument bool(final boolean value) {
        return (TranslationArgument)new TranslationArgumentImpl((Object)value);
    }
    
    @NotNull
    default TranslationArgument numeric(@NotNull final Number value) {
        return (TranslationArgument)new TranslationArgumentImpl((Object)Objects.requireNonNull(value, "value"));
    }
    
    @NotNull
    default TranslationArgument component(@NotNull final ComponentLike value) {
        if (value instanceof TranslationArgumentLike) {
            return ((TranslationArgumentLike)value).asTranslationArgument();
        }
        return (TranslationArgument)new TranslationArgumentImpl((Object)Objects.requireNonNull(Objects.requireNonNull(value, "value").asComponent(), "value.asComponent()"));
    }
    
    @NotNull
    Object value();
    
    @NotNull
    default TranslationArgument asTranslationArgument() {
        return this;
    }
}
