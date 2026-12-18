// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.bukkit.SkullType;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Rotatable;
import org.bukkit.block.BlockFace;
import net.minecraft.resources.Identifier;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.NamespacedKey;
import com.destroystokyo.paper.profile.SharedPlayerProfile;
import javax.annotation.Nullable;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import com.destroystokyo.paper.profile.PlayerProfile;
import net.minecraft.world.entity.player.PlayerSkin;
import com.mojang.datafixers.util.Either;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import com.google.common.base.Preconditions;
import org.bukkit.Bukkit;
import net.minecraft.util.Util;
import org.bukkit.OfflinePlayer;
import java.util.function.Function;
import net.minecraft.server.players.NameAndId;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import io.papermc.paper.datacomponent.item.PaperResolvableProfile;
import org.bukkit.Location;
import org.bukkit.World;
import net.minecraft.world.item.component.ResolvableProfile;
import org.bukkit.block.Skull;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

public class CraftSkull extends CraftBlockEntityState<SkullBlockEntity> implements Skull
{
    private static final int MAX_OWNER_LENGTH = 16;
    private ResolvableProfile profile;
    
    public CraftSkull(final World world, final SkullBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftSkull(final CraftSkull state, final Location location) {
        super(state, location);
    }
    
    public void load(final SkullBlockEntity blockEntity) {
        super.load(blockEntity);
        final ResolvableProfile owner = blockEntity.getOwnerProfile();
        if (owner != null) {
            this.profile = owner;
        }
    }
    
    @Override
    public io.papermc.paper.datacomponent.item.ResolvableProfile getProfile() {
        if (this.profile == null) {
            return null;
        }
        return new PaperResolvableProfile(this.profile);
    }
    
    @Override
    public void setProfile(final io.papermc.paper.datacomponent.item.ResolvableProfile profile) {
        if (profile == null) {
            this.profile = null;
            return;
        }
        this.profile = ((PaperResolvableProfile)profile).getHandle();
    }
    
    @Override
    public boolean hasOwner() {
        return this.profile != null;
    }
    
    @Override
    public String getOwner() {
        return this.hasOwner() ? this.profile.name().orElse(null) : null;
    }
    
    @Override
    public boolean setOwner(final String name) {
        if (name == null || name.length() > 16) {
            return false;
        }
        GameProfile profile = MinecraftServer.getServer().services().paper().filledProfileCache().getIfCached(name);
        if (profile == null) {
            profile = MinecraftServer.getServer().services().nameToIdCache().get(name).map((Function<? super NameAndId, ? extends GameProfile>)NameAndId::toUncompletedGameProfile).orElse(null);
        }
        if (profile == null) {
            return false;
        }
        this.profile = ResolvableProfile.createResolved(profile);
        return true;
    }
    
    @Override
    public OfflinePlayer getOwningPlayer() {
        if (this.hasOwner()) {
            final GameProfile gameProfile = this.profile.partialProfile();
            if (!gameProfile.id().equals(Util.NIL_UUID)) {
                return Bukkit.getOfflinePlayer(gameProfile.id());
            }
            if (!gameProfile.name().isEmpty()) {
                return Bukkit.getOfflinePlayer(gameProfile.name());
            }
        }
        return null;
    }
    
    @Override
    public void setOwningPlayer(final OfflinePlayer player) {
        Preconditions.checkNotNull(player, (Object)"player");
        if (player instanceof final CraftPlayer craftPlayer) {
            this.profile = ResolvableProfile.createResolved(craftPlayer.getProfile());
        }
        else {
            this.profile = new ResolvableProfile.Dynamic(Either.right(player.getUniqueId()), PlayerSkin.Patch.EMPTY);
        }
    }
    
    @Override
    public void setPlayerProfile(final PlayerProfile profile) {
        Preconditions.checkNotNull(profile, (Object)"profile");
        this.profile = CraftPlayerProfile.asResolvableProfileCopy(profile);
    }
    
    @Nullable
    @Override
    public PlayerProfile getPlayerProfile() {
        return (this.profile != null) ? new CraftPlayerProfile(this.profile) : null;
    }
    
    @Deprecated
    @Override
    public org.bukkit.profile.PlayerProfile getOwnerProfile() {
        if (!this.hasOwner()) {
            return null;
        }
        return new org.bukkit.craftbukkit.profile.CraftPlayerProfile(this.profile);
    }
    
    @Deprecated
    @Override
    public void setOwnerProfile(final org.bukkit.profile.PlayerProfile profile) {
        if (profile == null) {
            this.profile = null;
        }
        else {
            this.profile = ((SharedPlayerProfile)profile).buildResolvableProfile();
        }
    }
    
    @Override
    public NamespacedKey getNoteBlockSound() {
        final Identifier key = this.getSnapshot().getNoteBlockSound();
        return (key != null) ? CraftNamespacedKey.fromMinecraft(key) : null;
    }
    
    @Override
    public void setNoteBlockSound(@org.jetbrains.annotations.Nullable final NamespacedKey namespacedKey) {
        if (namespacedKey == null) {
            this.getSnapshot().noteBlockSound = null;
            return;
        }
        this.getSnapshot().noteBlockSound = CraftNamespacedKey.toMinecraft(namespacedKey);
    }
    
    @Override
    public BlockFace getRotation() {
        final BlockData blockData = this.getBlockData();
        BlockFace blockFace;
        if (blockData instanceof final Rotatable rotatable) {
            blockFace = rotatable.getRotation();
        }
        else {
            blockFace = ((Directional)blockData).getFacing();
        }
        return blockFace;
    }
    
    @Override
    public void setRotation(final BlockFace rotation) {
        final BlockData blockData = this.getBlockData();
        if (blockData instanceof final Rotatable rotatable) {
            rotatable.setRotation(rotation);
        }
        else {
            ((Directional)blockData).setFacing(rotation);
        }
        this.setBlockData(blockData);
    }
    
    @Override
    public SkullType getSkullType() {
        switch (this.getType()) {
            case SKELETON_SKULL:
            case SKELETON_WALL_SKULL: {
                return SkullType.SKELETON;
            }
            case WITHER_SKELETON_SKULL:
            case WITHER_SKELETON_WALL_SKULL: {
                return SkullType.WITHER;
            }
            case ZOMBIE_HEAD:
            case ZOMBIE_WALL_HEAD: {
                return SkullType.ZOMBIE;
            }
            case PIGLIN_HEAD:
            case PIGLIN_WALL_HEAD: {
                return SkullType.PIGLIN;
            }
            case PLAYER_HEAD:
            case PLAYER_WALL_HEAD: {
                return SkullType.PLAYER;
            }
            case CREEPER_HEAD:
            case CREEPER_WALL_HEAD: {
                return SkullType.CREEPER;
            }
            case DRAGON_HEAD:
            case DRAGON_WALL_HEAD: {
                return SkullType.DRAGON;
            }
            default: {
                throw new IllegalArgumentException("Unknown SkullType for " + String.valueOf(this.getType()));
            }
        }
    }
    
    @Override
    public void setSkullType(final SkullType skullType) {
        throw new UnsupportedOperationException("Must change block type");
    }
    
    public void applyTo(final SkullBlockEntity blockEntity) {
        super.applyTo(blockEntity);
        if (this.getSkullType() == SkullType.PLAYER) {
            blockEntity.owner = (this.hasOwner() ? this.profile : null);
        }
    }
    
    @Override
    public CraftSkull copy() {
        return new CraftSkull(this, null);
    }
    
    @Override
    public CraftSkull copy(final Location location) {
        return new CraftSkull(this, location);
    }
    
    @org.jetbrains.annotations.Nullable
    @Override
    public Component customName() {
        final SkullBlockEntity snapshot = this.getSnapshot();
        return (snapshot.customName == null) ? null : PaperAdventure.asAdventure(snapshot.customName);
    }
    
    @Override
    public void customName(@org.jetbrains.annotations.Nullable final Component customName) {
        final SkullBlockEntity snapshot = this.getSnapshot();
        snapshot.customName = ((customName == null) ? null : PaperAdventure.asVanilla(customName));
    }
}
