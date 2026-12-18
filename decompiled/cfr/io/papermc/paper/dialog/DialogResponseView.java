/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.dialog;

import net.kyori.adventure.nbt.api.BinaryTagHolder;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DialogResponseView {
    @Contract(pure=true)
    public BinaryTagHolder payload();

    @Contract(pure=true)
    public @Nullable String getText(String var1);

    @Contract(pure=true)
    public @Nullable Boolean getBoolean(String var1);

    @Contract(pure=true)
    public @Nullable Float getFloat(String var1);
}

