// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface CommandBlockHolder
{
    String getCommand();
    
    void setCommand(final String p0);
    
    Component lastOutput();
    
    void lastOutput(final Component p0);
    
    int getSuccessCount();
    
    void setSuccessCount(final int p0);
}
