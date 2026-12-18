// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.tag;

import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Locale;
import org.jetbrains.annotations.ApiStatus;
import java.util.Arrays;
import net.kyori.adventure.text.format.StyleBuilderApplicable;
import net.kyori.adventure.text.format.Style;
import java.util.function.Consumer;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.Component;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

public interface Tag
{
    @NotNull
    default PreProcess preProcessParsed(@NotNull final String content) {
        return (PreProcess)new PreProcessTagImpl((String)Objects.requireNonNull(content, "content"));
    }
    
    @NotNull
    default Tag inserting(@NotNull final Component content) {
        return new InsertingImpl(true, Objects.requireNonNull(content, "content must not be null"));
    }
    
    @NotNull
    default Tag inserting(@NotNull final ComponentLike value) {
        return inserting(Objects.requireNonNull(value, "value").asComponent());
    }
    
    @NotNull
    default Tag selfClosingInserting(@NotNull final Component content) {
        return new InsertingImpl(false, Objects.requireNonNull(content, "content must not be null"));
    }
    
    @NotNull
    default Tag selfClosingInserting(@NotNull final ComponentLike value) {
        return selfClosingInserting(Objects.requireNonNull(value, "value").asComponent());
    }
    
    @NotNull
    default Tag styling(final Consumer<Style.Builder> styles) {
        return (Tag)new CallbackStylingTagImpl((Consumer)styles);
    }
    
    @NotNull
    default Tag styling(@NotNull final StyleBuilderApplicable... actions) {
        Objects.requireNonNull(actions, "actions");
        for (int i = 0, length = actions.length; i < length; ++i) {
            if (actions[i] == null) {
                throw new NullPointerException("actions[" + i + "]");
            }
        }
        return new StylingTagImpl(Arrays.copyOf(actions, actions.length));
    }
    
    @ApiStatus.NonExtendable
    public interface Argument
    {
        @NotNull
        String value();
        
        @NotNull
        default String lowerValue() {
            return this.value().toLowerCase(Locale.ROOT);
        }
        
        default boolean isTrue() {
            return "true".equals(this.value()) || "on".equals(this.value());
        }
        
        default boolean isFalse() {
            return "false".equals(this.value()) || "off".equals(this.value());
        }
        
        @NotNull
        default OptionalInt asInt() {
            try {
                return OptionalInt.of(Integer.parseInt(this.value()));
            }
            catch (final NumberFormatException ex) {
                return OptionalInt.empty();
            }
        }
        
        @NotNull
        default OptionalDouble asDouble() {
            try {
                return OptionalDouble.of(Double.parseDouble(this.value()));
            }
            catch (final NumberFormatException ex) {
                return OptionalDouble.empty();
            }
        }
    }
}
