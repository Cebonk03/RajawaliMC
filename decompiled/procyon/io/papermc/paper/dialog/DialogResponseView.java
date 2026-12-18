// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.dialog;

import org.jetbrains.annotations.Contract;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DialogResponseView
{
    @Contract(pure = true)
    BinaryTagHolder payload();
    
    @Contract(pure = true)
    String getText(final String p0);
    
    @Contract(pure = true)
    Boolean getBoolean(final String p0);
    
    @Contract(pure = true)
    Float getFloat(final String p0);
}
