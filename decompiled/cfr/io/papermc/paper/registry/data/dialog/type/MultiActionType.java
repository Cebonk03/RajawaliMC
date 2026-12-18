/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.type;

import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.util.List;
import org.checkerframework.checker.index.qual.Positive;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public non-sealed interface MultiActionType
extends DialogType {
    @Contract(pure=true)
    public @Unmodifiable List<ActionButton> actions();

    @Contract(pure=true)
    public @Nullable ActionButton exitAction();

    @Contract(pure=true)
    public @Positive int columns();

    @ApiStatus.NonExtendable
    public static interface Builder {
        @Contract(value="_ -> this", mutates="this")
        public Builder exitAction(@Nullable ActionButton var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder columns(@Positive int var1);

        @Contract(value="-> new", pure=true)
        public MultiActionType build();
    }
}

