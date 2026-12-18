/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.potion;

import io.papermc.paper.potion.SuspiciousEffectEntry;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
record SuspiciousEffectEntryImpl(PotionEffectType effect, int duration) implements SuspiciousEffectEntry
{
    private static transient /* synthetic */ String wfOwUhzhDU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
}

