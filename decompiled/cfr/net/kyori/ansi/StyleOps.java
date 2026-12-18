/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.ansi;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;

public interface StyleOps<S> {
    public static final int COLOR_UNSET = -1;

    public State bold(@NotNull S var1);

    public State italics(@NotNull S var1);

    public State underlined(@NotNull S var1);

    public State strikethrough(@NotNull S var1);

    public State obfuscated(@NotNull S var1);

    public @Range(from=-1L, to=0xFFFFFFL) int color(@NotNull S var1);

    @Nullable
    public String font(@NotNull S var1);

    public static enum State {
        TRUE,
        FALSE,
        UNSET;

    }
}

