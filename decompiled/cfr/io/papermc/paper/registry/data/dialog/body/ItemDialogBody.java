/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.body;

import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.body.PlainMessageDialogBody;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public non-sealed interface ItemDialogBody
extends DialogBody {
    @Contract(pure=true)
    public ItemStack item();

    @Contract(pure=true)
    public @Nullable PlainMessageDialogBody description();

    @Contract(pure=true)
    public boolean showDecorations();

    @Contract(pure=true)
    public boolean showTooltip();

    @Contract(pure=true)
    public @Range(from=1L, to=256L) int width();

    @Contract(pure=true)
    public @Range(from=1L, to=256L) int height();

    @ApiStatus.NonExtendable
    public static interface Builder {
        @Contract(value="_ -> this", mutates="this")
        public Builder description(@Nullable PlainMessageDialogBody var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder showDecorations(boolean var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder showTooltip(boolean var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder width(@Range(from=1L, to=256L) int var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder height(@Range(from=1L, to=256L) int var1);

        @Contract(value="-> new", pure=true)
        public ItemDialogBody build();
    }
}

