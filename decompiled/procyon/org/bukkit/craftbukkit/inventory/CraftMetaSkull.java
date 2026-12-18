// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import java.util.UUID;
import java.util.Optional;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import com.destroystokyo.paper.profile.SharedPlayerProfile;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import com.mojang.datafixers.util.Either;
import net.minecraft.server.MinecraftServer;
import com.mojang.authlib.GameProfile;
import net.minecraft.util.Util;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.Nullable;
import java.util.concurrent.Executor;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.profile.CraftPlayerProfile;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import org.bukkit.NamespacedKey;
import org.bukkit.profile.PlayerProfile;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ResolvableProfile;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.SkullMeta;

@DelegateDeserialization(SerializableMeta.class)
class CraftMetaSkull extends CraftMetaItem implements SkullMeta
{
    static final ItemMetaKeyType<ResolvableProfile> SKULL_PROFILE;
    static final ItemMetaKey SKULL_OWNER;
    static final ItemMetaKey BLOCK_ENTITY_TAG;
    static final ItemMetaKeyType<Identifier> NOTE_BLOCK_SOUND;
    static final int MAX_OWNER_LENGTH = 16;
    private ResolvableProfile profile;
    private Identifier noteBlockSound;
    
    CraftMetaSkull(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaSkull skullMeta) {
            this.setProfile(skullMeta.profile);
            this.noteBlockSound = skullMeta.noteBlockSound;
        }
    }
    
    CraftMetaSkull(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaSkull.SKULL_PROFILE).ifPresent(this::setProfile);
        CraftMetaItem.getOrEmpty(tag, CraftMetaSkull.NOTE_BLOCK_SOUND).ifPresent(noteBlockSound -> this.noteBlockSound = noteBlockSound);
    }
    
    CraftMetaSkull(final Map<String, Object> map) {
        super(map);
        if (this.profile == null) {
            final Object object = map.get(CraftMetaSkull.SKULL_OWNER.BUKKIT);
            if (object instanceof final PlayerProfile playerProfile) {
                this.setOwnerProfile(playerProfile);
            }
            else {
                this.setOwner(SerializableMeta.getString(map, CraftMetaSkull.SKULL_OWNER.BUKKIT, true));
            }
        }
        if (this.noteBlockSound == null) {
            final Object object = map.get(CraftMetaSkull.NOTE_BLOCK_SOUND.BUKKIT);
            if (object != null) {
                this.setNoteBlockSound(NamespacedKey.fromString(object.toString()));
            }
        }
    }
    
    @Override
    void deserializeInternal(final CompoundTag tag, final Object context) {
        super.deserializeInternal(tag, context);
        tag.getCompound(CraftMetaSkull.SKULL_PROFILE.NBT).ifPresent(skullTag -> {
            skullTag.read("Id", UUIDUtil.STRING_CODEC).ifPresent(legacyId -> skullTag.store("Id", UUIDUtil.CODEC, legacyId));
            ResolvableProfile.CODEC.parse((DynamicOps<CompoundTag>)NbtOps.INSTANCE, skullTag).result().ifPresent((Consumer<? super Object>)this::setProfile);
            return;
        });
        tag.getCompound(CraftMetaSkull.BLOCK_ENTITY_TAG.NBT).flatMap(blockEntityTag -> blockEntityTag.copy().getString(CraftMetaSkull.NOTE_BLOCK_SOUND.NBT)).ifPresent(noteBlockSound -> this.noteBlockSound = Identifier.tryParse(noteBlockSound));
    }
    
    private void setProfile(final ResolvableProfile profile) {
        this.profile = profile;
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.hasOwner()) {
            tag.put(CraftMetaSkull.SKULL_PROFILE, this.profile);
            final PlayerProfile ownerProfile = new CraftPlayerProfile(this.profile);
            if (ownerProfile.getTextures().isEmpty()) {
                ownerProfile.update().thenAcceptAsync(filledProfile -> {
                    this.setOwnerProfile(filledProfile);
                    tag.skullCallback(this.profile);
                    return;
                }, (Executor)((CraftServer)Bukkit.getServer()).getServer());
            }
        }
        if (this.noteBlockSound != null) {
            tag.put(CraftMetaSkull.NOTE_BLOCK_SOUND, this.noteBlockSound);
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isSkullEmpty();
    }
    
    boolean isSkullEmpty() {
        return this.profile == null && this.noteBlockSound == null;
    }
    
    @Override
    public CraftMetaSkull clone() {
        return (CraftMetaSkull)super.clone();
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
    public void setPlayerProfile(final com.destroystokyo.paper.profile.PlayerProfile profile) {
        this.setProfile((profile == null) ? null : com.destroystokyo.paper.profile.CraftPlayerProfile.asResolvableProfileCopy(profile));
    }
    
    @Nullable
    @Override
    public com.destroystokyo.paper.profile.PlayerProfile getPlayerProfile() {
        return (this.profile != null) ? new com.destroystokyo.paper.profile.CraftPlayerProfile(this.profile) : null;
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
    public boolean setOwner(final String name) {
        if (name != null && name.length() > 16) {
            return false;
        }
        if (name == null) {
            this.setProfile(null);
        }
        else {
            final ServerPlayer player = MinecraftServer.getServer().getPlayerList().getPlayerByName(name);
            this.setProfile((player != null) ? ResolvableProfile.createResolved(player.getGameProfile()) : new ResolvableProfile.Dynamic(Either.left(name), PlayerSkin.Patch.EMPTY));
        }
        return true;
    }
    
    @Override
    public boolean setOwningPlayer(final OfflinePlayer owner) {
        if (owner == null) {
            this.setProfile(null);
        }
        else if (owner instanceof final CraftPlayer craftPlayer) {
            this.setProfile(ResolvableProfile.createResolved(craftPlayer.getProfile()));
        }
        else {
            this.setProfile(new ResolvableProfile.Dynamic(Either.right(owner.getUniqueId()), PlayerSkin.Patch.EMPTY));
        }
        return true;
    }
    
    @Deprecated
    @Override
    public PlayerProfile getOwnerProfile() {
        if (!this.hasOwner()) {
            return null;
        }
        return new CraftPlayerProfile(this.profile);
    }
    
    @Deprecated
    @Override
    public void setOwnerProfile(final PlayerProfile profile) {
        if (profile instanceof final SharedPlayerProfile sharedProfile) {
            this.setProfile(sharedProfile.buildResolvableProfile());
        }
        else {
            this.setProfile(null);
        }
    }
    
    @Override
    public void setNoteBlockSound(final NamespacedKey noteBlockSound) {
        if (noteBlockSound == null) {
            this.noteBlockSound = null;
        }
        else {
            this.noteBlockSound = CraftNamespacedKey.toMinecraft(noteBlockSound);
        }
    }
    
    @Override
    public NamespacedKey getNoteBlockSound() {
        return (this.noteBlockSound == null) ? null : CraftNamespacedKey.fromMinecraft(this.noteBlockSound);
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasOwner()) {
            hash = 61 * hash + this.profile.hashCode();
        }
        if (this.noteBlockSound != null) {
            hash = 61 * hash + this.noteBlockSound.hashCode();
        }
        return (original != hash) ? (CraftMetaSkull.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaSkull other) {
            return Objects.equals(this.profile, other.profile) && Objects.equals(this.noteBlockSound, other.noteBlockSound);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaSkull || this.isSkullEmpty());
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasOwner()) {
            builder.put(CraftMetaSkull.SKULL_OWNER.BUKKIT, new com.destroystokyo.paper.profile.CraftPlayerProfile(this.profile));
        }
        final NamespacedKey noteBlockSound = this.getNoteBlockSound();
        if (noteBlockSound != null) {
            builder.put(CraftMetaSkull.NOTE_BLOCK_SOUND.BUKKIT, noteBlockSound.toString());
        }
        return builder;
    }
    
    static {
        SKULL_PROFILE = new ItemMetaKeyType<ResolvableProfile>(DataComponents.PROFILE, "SkullProfile");
        SKULL_OWNER = new ItemMetaKey("skull-owner");
        BLOCK_ENTITY_TAG = new ItemMetaKey("BlockEntityTag");
        NOTE_BLOCK_SOUND = new ItemMetaKeyType<Identifier>(DataComponents.NOTE_BLOCK_SOUND, "note_block_sound");
    }
}
