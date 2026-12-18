/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.key;

import net.kyori.adventure.key.KeyPattern;
import org.jetbrains.annotations.NotNull;

public interface Namespaced {
    @KeyPattern.Namespace
    @NotNull
    public String namespace();
}

