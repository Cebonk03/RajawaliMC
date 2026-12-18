/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.input;

import io.papermc.paper.registry.data.dialog.input.DialogInput;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.NonExtendable
public non-sealed interface BooleanDialogInput
extends DialogInput {
    @Contract(pure=true)
    public Component label();

    @Contract(pure=true)
    public boolean initial();

    @Contract(pure=true)
    public String onTrue();

    @Contract(pure=true)
    public String onFalse();

    @ApiStatus.NonExtendable
    public static interface Builder {
        @Contract(value="_ -> this", mutates="this")
        public Builder initial(boolean var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder onTrue(String var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder onFalse(String var1);

        @Contract(value="-> new", pure=true)
        public BooleanDialogInput build();
    }
}

