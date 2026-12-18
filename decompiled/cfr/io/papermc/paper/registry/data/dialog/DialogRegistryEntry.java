/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.registry.set.RegistryValueSetBuilder;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.NonExtendable
public interface DialogRegistryEntry {
    @Contract(pure=true)
    public DialogBase base();

    @Contract(pure=true)
    public DialogType type();

    @ApiStatus.NonExtendable
    public static interface Builder
    extends DialogRegistryEntry,
    RegistryBuilder<Dialog> {
        @Contract(value="-> new", pure=true)
        public RegistryValueSetBuilder<Dialog, Builder> registryValueSet();

        @Contract(value="_ -> this", mutates="this")
        public Builder base(DialogBase var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder type(DialogType var1);
    }
}

