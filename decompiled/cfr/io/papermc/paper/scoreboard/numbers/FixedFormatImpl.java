/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.scoreboard.numbers;

import io.papermc.paper.scoreboard.numbers.FixedFormat;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
record FixedFormatImpl(Component component) implements FixedFormat
{
    private static transient /* synthetic */ String FJzUSIeprA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Component asComponent() {
        return this.component();
    }
}

