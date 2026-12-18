/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface SkullMeta
extends ItemMeta {
    @Deprecated(since="1.12.1")
    @Nullable
    public String getOwner();

    public boolean hasOwner();

    @Deprecated(since="1.12.1")
    public boolean setOwner(@Nullable String var1);

    public void setPlayerProfile(@Nullable PlayerProfile var1);

    @Nullable
    public PlayerProfile getPlayerProfile();

    @Nullable
    public OfflinePlayer getOwningPlayer();

    public boolean setOwningPlayer(@Nullable OfflinePlayer var1);

    @Deprecated
    @Nullable
    public org.bukkit.profile.PlayerProfile getOwnerProfile();

    @Deprecated
    public void setOwnerProfile(@Nullable org.bukkit.profile.PlayerProfile var1);

    public void setNoteBlockSound(@Nullable NamespacedKey var1);

    @Nullable
    public NamespacedKey getNoteBlockSound();

    @Override
    @NotNull
    public SkullMeta clone();
}

