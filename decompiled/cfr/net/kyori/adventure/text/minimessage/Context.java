/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage;

import net.kyori.adventure.pointer.Pointered;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.NonExtendable
public interface Context {
    @Nullable
    public Pointered target();

    @NotNull
    public Pointered targetOrThrow();

    @NotNull
    public <T extends Pointered> T targetAsType(@NotNull Class<T> var1);

    @NotNull
    public Component deserialize(@NotNull String var1);

    @NotNull
    public Component deserialize(@NotNull String var1, @NotNull TagResolver var2);

    @NotNull
    public Component deserialize(@NotNull String var1, TagResolver ... var2);

    @NotNull
    public ParsingException newException(@NotNull String var1, @NotNull ArgumentQueue var2);

    @NotNull
    public ParsingException newException(@NotNull String var1);

    @NotNull
    public ParsingException newException(@NotNull String var1, @Nullable Throwable var2, @NotNull ArgumentQueue var3);

    public boolean emitVirtuals();
}

