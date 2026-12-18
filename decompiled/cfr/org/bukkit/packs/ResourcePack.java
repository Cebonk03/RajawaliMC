/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.packs;

import java.util.UUID;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ResourcePack {
    @NotNull
    public UUID getId();

    @NotNull
    public String getUrl();

    @Nullable
    public String getHash();

    @Nullable
    public String getPrompt();

    public boolean isRequired();
}

