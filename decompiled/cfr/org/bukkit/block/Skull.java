/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.SkullType;
import org.bukkit.block.BlockFace;
import org.bukkit.block.TileState;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Skull
extends TileState {
    @Nullable
    public ResolvableProfile getProfile();

    public void setProfile(@Nullable ResolvableProfile var1);

    @Deprecated(since="1.21.9")
    public boolean hasOwner();

    @Deprecated(since="1.9.4")
    @Nullable
    public String getOwner();

    @Deprecated(since="1.9.4")
    @Contract(value="null -> false")
    public boolean setOwner(@Nullable String var1);

    @Deprecated(since="1.21.9")
    @Nullable
    public OfflinePlayer getOwningPlayer();

    @Deprecated(since="1.21.9")
    public void setOwningPlayer(@NotNull OfflinePlayer var1);

    @Deprecated(since="1.21.9")
    public void setPlayerProfile(@NotNull PlayerProfile var1);

    @Deprecated(since="1.21.9")
    @Nullable
    public PlayerProfile getPlayerProfile();

    @Deprecated
    @Nullable
    public org.bukkit.profile.PlayerProfile getOwnerProfile();

    @Deprecated
    public void setOwnerProfile(@Nullable org.bukkit.profile.PlayerProfile var1);

    @Nullable
    public NamespacedKey getNoteBlockSound();

    public void setNoteBlockSound(@Nullable NamespacedKey var1);

    @Deprecated(since="1.13")
    @NotNull
    public BlockFace getRotation();

    @Deprecated(since="1.13")
    public void setRotation(@NotNull BlockFace var1);

    @Deprecated(since="1.13", forRemoval=true)
    @NotNull
    public SkullType getSkullType();

    @Deprecated(since="1.13", forRemoval=true)
    @Contract(value="_ -> fail")
    public void setSkullType(SkullType var1);

    @Nullable
    public Component customName();

    public void customName(@Nullable Component var1);
}

