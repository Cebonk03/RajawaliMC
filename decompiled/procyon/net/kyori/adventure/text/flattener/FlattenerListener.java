// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.flattener;

import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.format.Style;

@FunctionalInterface
public interface FlattenerListener
{
    default void pushStyle(@NotNull final Style style) {
    }
    
    void component(@NotNull final String text);
    
    default boolean shouldContinue() {
        return true;
    }
    
    default void popStyle(@NotNull final Style style) {
    }
}
