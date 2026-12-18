// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import net.kyori.adventure.text.Component;
import java.net.URI;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public interface ServerLinks
{
    @Nullable
    ServerLink getLink(@NotNull final Type p0);
    
    @NotNull
    List<ServerLink> getLinks();
    
    @NotNull
    ServerLink setLink(@NotNull final Type p0, @NotNull final URI p1);
    
    @NotNull
    ServerLink addLink(@NotNull final Type p0, @NotNull final URI p1);
    
    @NotNull
    ServerLink addLink(@NotNull final Component p0, @NotNull final URI p1);
    
    @Deprecated
    @NotNull
    ServerLink addLink(@NotNull final String p0, @NotNull final URI p1);
    
    boolean removeLink(@NotNull final ServerLink p0);
    
    @NotNull
    ServerLinks copy();
    
    public enum Type
    {
        REPORT_BUG, 
        COMMUNITY_GUIDELINES, 
        SUPPORT, 
        STATUS, 
        FEEDBACK, 
        COMMUNITY, 
        WEBSITE, 
        FORUMS, 
        NEWS, 
        ANNOUNCEMENTS;
    }
    
    public interface ServerLink
    {
        @Nullable
        Type getType();
        
        @NotNull
        Component displayName();
        
        @Deprecated
        @NotNull
        String getDisplayName();
        
        @NotNull
        URI getUrl();
    }
}
