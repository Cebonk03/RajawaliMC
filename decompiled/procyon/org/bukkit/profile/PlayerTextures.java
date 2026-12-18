// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.profile;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.net.URL;

public interface PlayerTextures
{
    boolean isEmpty();
    
    void clear();
    
    @Nullable
    URL getSkin();
    
    void setSkin(@Nullable final URL p0);
    
    void setSkin(@Nullable final URL p0, @Nullable final SkinModel p1);
    
    @NotNull
    SkinModel getSkinModel();
    
    @Nullable
    URL getCape();
    
    void setCape(@Nullable final URL p0);
    
    long getTimestamp();
    
    boolean isSigned();
    
    public enum SkinModel
    {
        CLASSIC, 
        SLIM;
    }
}
