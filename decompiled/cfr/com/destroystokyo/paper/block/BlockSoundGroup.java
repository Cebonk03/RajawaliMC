/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.block;

import org.bukkit.Sound;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval=true, since="1.18.2")
public interface BlockSoundGroup {
    @Deprecated(forRemoval=true, since="1.18.2")
    @NotNull
    public Sound getBreakSound();

    @Deprecated(forRemoval=true, since="1.18.2")
    @NotNull
    public Sound getStepSound();

    @Deprecated(forRemoval=true, since="1.18.2")
    @NotNull
    public Sound getPlaceSound();

    @Deprecated(forRemoval=true, since="1.18.2")
    @NotNull
    public Sound getHitSound();

    @Deprecated(forRemoval=true, since="1.18.2")
    @NotNull
    public Sound getFallSound();
}

