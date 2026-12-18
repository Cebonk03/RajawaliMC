/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.scoreboard.numbers;

import io.papermc.paper.scoreboard.numbers.StyledFormat;
import net.kyori.adventure.text.format.Style;
import org.jspecify.annotations.NullMarked;

@NullMarked
record StyledFormatImpl(Style style) implements StyledFormat
{
    static final StyledFormat NO_STYLE = new StyledFormatImpl(Style.empty());
    private static transient /* synthetic */ String RKqZMxzgGM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void styleApply(Style.Builder style) {
        style.merge(this.style);
    }
}

