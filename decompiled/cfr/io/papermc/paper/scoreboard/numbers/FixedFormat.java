/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.scoreboard.numbers;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface FixedFormat
extends NumberFormat,
ComponentLike {
    public Component component();
}

