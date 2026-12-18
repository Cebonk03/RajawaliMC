// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.packs;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.UUID;

public interface ResourcePack
{
    @NotNull
    UUID getId();
    
    @NotNull
    String getUrl();
    
    @Nullable
    String getHash();
    
    @Nullable
    String getPrompt();
    
    boolean isRequired();
}
