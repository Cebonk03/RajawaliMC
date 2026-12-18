// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datapack;

import org.jetbrains.annotations.Contract;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface Datapack extends DiscoveredDatapack
{
    boolean isEnabled();
    
    void setEnabled(final boolean p0);
    
    @Contract(pure = true, value = "-> new")
    Component computeDisplayName();
    
    public enum Compatibility
    {
        TOO_OLD, 
        TOO_NEW, 
        COMPATIBLE;
    }
    
    public enum Position
    {
        TOP, 
        BOTTOM;
    }
}
