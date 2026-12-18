// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.chat;

import net.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.Component;
import java.time.Instant;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.ComponentLike;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.examination.Examinable;
import net.kyori.adventure.identity.Identified;

@ApiStatus.NonExtendable
public interface SignedMessage extends Identified, Examinable
{
    @Contract(value = "_ -> new", pure = true)
    @NotNull
    default SignedMessage.Signature signature(final byte[] signature) {
        return (SignedMessage.Signature)new SignedMessageImpl.SignatureImpl(signature);
    }
    
    @Contract(value = "_, _ -> new", pure = true)
    @NotNull
    default SignedMessage system(@NotNull final String message, @Nullable final ComponentLike unsignedContent) {
        return (SignedMessage)new SignedMessageImpl(message, ComponentLike.unbox(unsignedContent));
    }
    
    @Contract(pure = true)
    @NotNull
    Instant timestamp();
    
    @Contract(pure = true)
    long salt();
    
    @Contract(pure = true)
    @Nullable
    SignedMessage.Signature signature();
    
    @Contract(pure = true)
    @Nullable
    Component unsignedContent();
    
    @Contract(pure = true)
    @NotNull
    String message();
    
    @Contract(pure = true)
    default boolean isSystem() {
        return this.identity() == Identity.nil();
    }
    
    @Contract(pure = true)
    default boolean canDelete() {
        return this.signature() != null;
    }
    
    @NotNull
    default Stream<? extends ExaminableProperty> examinableProperties() {
        return Stream.of((ExaminableProperty[])new ExaminableProperty[] { ExaminableProperty.of("timestamp", (Object)this.timestamp()), ExaminableProperty.of("salt", this.salt()), ExaminableProperty.of("signature", (Object)this.signature()), ExaminableProperty.of("unsignedContent", (Object)this.unsignedContent()), ExaminableProperty.of("message", this.message()) });
    }
}
