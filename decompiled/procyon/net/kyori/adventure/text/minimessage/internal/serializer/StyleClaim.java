// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.internal.serializer;

import org.jetbrains.annotations.Nullable;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.BiConsumer;
import net.kyori.adventure.text.format.Style;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;

public interface StyleClaim<V>
{
    @NotNull
    default <T> StyleClaim<T> claim(@NotNull final String claimKey, @NotNull final Function<Style, T> lens, @NotNull final BiConsumer<T, TokenEmitter> emitable) {
        return claim(claimKey, lens, $ -> true, emitable);
    }
    
    @NotNull
    default <T> StyleClaim<T> claim(@NotNull final String claimKey, @NotNull final Function<Style, T> lens, @NotNull final Predicate<T> filter, @NotNull final BiConsumer<T, TokenEmitter> emitable) {
        return new StyleClaimImpl<T>(Objects.requireNonNull(claimKey, "claimKey"), Objects.requireNonNull(lens, "lens"), Objects.requireNonNull(filter, "filter"), Objects.requireNonNull(emitable, "emitable"));
    }
    
    @NotNull
    String claimKey();
    
    @Nullable
    Emitable apply(@NotNull final Style style);
}
