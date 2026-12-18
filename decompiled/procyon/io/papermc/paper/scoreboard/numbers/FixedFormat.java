// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.scoreboard.numbers;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.text.ComponentLike;

@NullMarked
public interface FixedFormat extends NumberFormat, ComponentLike
{
    Component component();
}
