// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.scoreboard.numbers;

import net.kyori.adventure.text.format.Style;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.text.format.StyleBuilderApplicable;

@NullMarked
public interface StyledFormat extends NumberFormat, StyleBuilderApplicable
{
    Style style();
}
