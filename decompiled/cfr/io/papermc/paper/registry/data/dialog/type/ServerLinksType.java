/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.type;

import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import org.checkerframework.checker.index.qual.Positive;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public non-sealed interface ServerLinksType
extends DialogType {
    @Contract(pure=true)
    public @Nullable ActionButton exitAction();

    @Contract(pure=true)
    public @Positive int columns();

    @Contract(pure=true)
    public @Range(from=1L, to=1024L) int buttonWidth();
}

