// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.ansi;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface StyleOps<S>
{
    public static final int COLOR_UNSET = -1;
    
    State bold(@NotNull final S style);
    
    State italics(@NotNull final S style);
    
    State underlined(@NotNull final S style);
    
    State strikethrough(@NotNull final S style);
    
    State obfuscated(@NotNull final S style);
    
    int color(@NotNull final S style);
    
    @Nullable
    String font(@NotNull final S style);
    
    public enum State
    {
        TRUE, 
        FALSE, 
        UNSET;
    }
}
