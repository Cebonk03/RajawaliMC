/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.input;

import io.papermc.paper.registry.data.dialog.input.DialogInput;
import net.kyori.adventure.text.Component;
import org.checkerframework.checker.index.qual.Positive;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public non-sealed interface NumberRangeDialogInput
extends DialogInput {
    @Contract(pure=true)
    public @Range(from=1L, to=1024L) int width();

    @Contract(pure=true)
    public Component label();

    @Contract(pure=true)
    public String labelFormat();

    @Contract(pure=true)
    public float start();

    @Contract(pure=true)
    public float end();

    @Contract(pure=true)
    public @Nullable Float initial();

    @Contract(pure=true)
    public @Positive @Nullable Float step();

    @ApiStatus.NonExtendable
    public static interface Builder {
        @Contract(value="_ -> this", mutates="this")
        public Builder width(@Range(from=1L, to=1024L) int var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder labelFormat(String var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder initial(@Nullable Float var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder step(@Positive @Nullable Float var1);

        @Contract(pure=true, value="-> new")
        public NumberRangeDialogInput build();
    }
}

