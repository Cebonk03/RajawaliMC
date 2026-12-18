// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.sign;

import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.Component;
import java.util.List;
import org.bukkit.material.Colorable;

public interface SignSide extends Colorable
{
    @NotNull
    List<Component> lines();
    
    @NotNull
    Component line(final int p0) throws IndexOutOfBoundsException;
    
    void line(final int p0, final Component p1) throws IndexOutOfBoundsException;
    
    @Deprecated
    @NotNull
    String[] getLines();
    
    @Deprecated
    @NotNull
    String getLine(final int p0) throws IndexOutOfBoundsException;
    
    @Deprecated
    void setLine(final int p0, @NotNull final String p1) throws IndexOutOfBoundsException;
    
    boolean isGlowingText();
    
    void setGlowingText(final boolean p0);
}
