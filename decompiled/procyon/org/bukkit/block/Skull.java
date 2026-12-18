// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import net.kyori.adventure.text.Component;
import org.bukkit.SkullType;
import org.bukkit.NamespacedKey;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.jetbrains.annotations.NotNull;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import io.papermc.paper.datacomponent.item.ResolvableProfile;

public interface Skull extends TileState
{
    @Nullable
    ResolvableProfile getProfile();
    
    void setProfile(@Nullable final ResolvableProfile p0);
    
    @Deprecated(since = "1.21.9")
    boolean hasOwner();
    
    @Deprecated(since = "1.9.4")
    @Nullable
    String getOwner();
    
    @Deprecated(since = "1.9.4")
    @Contract("null -> false")
    boolean setOwner(@Nullable final String p0);
    
    @Deprecated(since = "1.21.9")
    @Nullable
    OfflinePlayer getOwningPlayer();
    
    @Deprecated(since = "1.21.9")
    void setOwningPlayer(@NotNull final OfflinePlayer p0);
    
    @Deprecated(since = "1.21.9")
    void setPlayerProfile(@NotNull final PlayerProfile p0);
    
    @Deprecated(since = "1.21.9")
    @Nullable
    PlayerProfile getPlayerProfile();
    
    @Deprecated
    @Nullable
    org.bukkit.profile.PlayerProfile getOwnerProfile();
    
    @Deprecated
    void setOwnerProfile(@Nullable final org.bukkit.profile.PlayerProfile p0);
    
    @Nullable
    NamespacedKey getNoteBlockSound();
    
    void setNoteBlockSound(@Nullable final NamespacedKey p0);
    
    @Deprecated(since = "1.13")
    @NotNull
    BlockFace getRotation();
    
    @Deprecated(since = "1.13")
    void setRotation(@NotNull final BlockFace p0);
    
    @Deprecated(since = "1.13", forRemoval = true)
    @NotNull
    SkullType getSkullType();
    
    @Deprecated(since = "1.13", forRemoval = true)
    @Contract("_ -> fail")
    void setSkullType(final SkullType p0);
    
    @Nullable
    Component customName();
    
    void customName(@Nullable final Component p0);
}
