/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

public interface Nameable {
    public @Nullable Component customName();

    public void customName(@Nullable Component var1);

    @Deprecated
    @Nullable
    public String getCustomName();

    @Deprecated
    public void setCustomName(@Nullable String var1);
}

