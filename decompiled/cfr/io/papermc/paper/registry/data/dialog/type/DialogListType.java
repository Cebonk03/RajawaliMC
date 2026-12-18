/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.type;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.registry.set.RegistrySet;
import org.checkerframework.checker.index.qual.Positive;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public non-sealed interface DialogListType
extends DialogType {
    @Contract(pure=true)
    public RegistrySet<Dialog> dialogs();

    @Contract(pure=true)
    public @Nullable ActionButton exitAction();

    @Contract(pure=true)
    public @Positive int columns();

    @Contract(pure=true)
    public @Range(from=1L, to=1024L) int buttonWidth();

    @ApiStatus.NonExtendable
    public static interface Builder {
        @Contract(value="_ -> this", mutates="this")
        public Builder exitAction(@Nullable ActionButton var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder columns(@Positive int var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder buttonWidth(@Range(from=1L, to=1024L) int var1);

        @Contract(value="-> new", pure=true)
        public DialogListType build();
    }
}

