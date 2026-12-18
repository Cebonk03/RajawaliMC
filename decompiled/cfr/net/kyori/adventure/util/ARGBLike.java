/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.util;

import net.kyori.adventure.util.RGBLike;
import org.jetbrains.annotations.Range;

public interface ARGBLike
extends RGBLike {
    public @Range(from=0L, to=255L) int alpha();
}

