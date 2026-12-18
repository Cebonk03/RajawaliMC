// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.Color;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

public interface TextDisplay extends Display
{
    @Deprecated
    @Nullable
    String getText();
    
    @Deprecated
    void setText(@Nullable final String p0);
    
    Component text();
    
    void text(final Component p0);
    
    int getLineWidth();
    
    void setLineWidth(final int p0);
    
    @Nullable
    Color getBackgroundColor();
    
    void setBackgroundColor(@Nullable final Color p0);
    
    byte getTextOpacity();
    
    void setTextOpacity(final byte p0);
    
    boolean isShadowed();
    
    void setShadowed(final boolean p0);
    
    boolean isSeeThrough();
    
    void setSeeThrough(final boolean p0);
    
    boolean isDefaultBackground();
    
    void setDefaultBackground(final boolean p0);
    
    @NotNull
    TextAlignment getAlignment();
    
    void setAlignment(@NotNull final TextAlignment p0);
    
    public enum TextAlignment
    {
        CENTER, 
        LEFT, 
        RIGHT;
    }
}
