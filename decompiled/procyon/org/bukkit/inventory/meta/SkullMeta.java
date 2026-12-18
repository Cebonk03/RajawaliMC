// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.jetbrains.annotations.Nullable;

public interface SkullMeta extends ItemMeta
{
    @Deprecated(since = "1.12.1")
    @Nullable
    String getOwner();
    
    boolean hasOwner();
    
    @Deprecated(since = "1.12.1")
    boolean setOwner(@Nullable final String p0);
    
    void setPlayerProfile(@Nullable final PlayerProfile p0);
    
    @Nullable
    PlayerProfile getPlayerProfile();
    
    @Nullable
    OfflinePlayer getOwningPlayer();
    
    boolean setOwningPlayer(@Nullable final OfflinePlayer p0);
    
    @Deprecated
    @Nullable
    org.bukkit.profile.PlayerProfile getOwnerProfile();
    
    @Deprecated
    void setOwnerProfile(@Nullable final org.bukkit.profile.PlayerProfile p0);
    
    void setNoteBlockSound(@Nullable final NamespacedKey p0);
    
    @Nullable
    NamespacedKey getNoteBlockSound();
    
    @NotNull
    SkullMeta clone();
}
