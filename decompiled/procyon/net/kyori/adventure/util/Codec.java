// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.util;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public interface Codec<D, E, DX extends Throwable, EX extends Throwable>
{
    @NotNull
    default <D, E, DX extends Throwable, EX extends Throwable> Codec<D, E, DX, EX> codec(@NotNull final Codec.Decoder<D, E, DX> decoder, @NotNull final Codec.Encoder<D, E, EX> encoder) {
        return (Codec<D, E, DX, EX>)new Codec.Codec$1((Codec.Decoder)decoder, (Codec.Encoder)encoder);
    }
    
    @Deprecated
    @ApiStatus.ScheduledForRemoval(inVersion = "5.0.0")
    @NotNull
    default <D, E, DX extends Throwable, EX extends Throwable> Codec<D, E, DX, EX> of(@NotNull final Codec.Decoder<D, E, DX> decoder, @NotNull final Codec.Encoder<D, E, EX> encoder) {
        return (Codec<D, E, DX, EX>)new Codec.Codec$2((Codec.Decoder)decoder, (Codec.Encoder)encoder);
    }
    
    @NotNull
    D decode(@NotNull final E encoded) throws DX, Throwable;
    
    @NotNull
    E encode(@NotNull final D decoded) throws EX, Throwable;
}
