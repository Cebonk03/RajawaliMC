/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.scoreboard.numbers;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.StyleBuilderApplicable;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface StyledFormat
extends NumberFormat,
StyleBuilderApplicable {
    public Style style();
}

