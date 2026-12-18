package org.bukkit.craftbukkit.inventory;

import com.destroystokyo.paper.profile.SharedPlayerProfile;
import com.google.common.collect.ImmutableMap;
import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Either;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.profile.CraftPlayerProfile;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;
import org.jetbrains.annotations.Nullable;

@DelegateDeserialization(SerializableMeta.class)
class CraftMetaSkull extends CraftMetaItem implements SkullMeta {
   static final CraftMetaItem.ItemMetaKeyType<ResolvableProfile> SKULL_PROFILE = new CraftMetaItem.ItemMetaKeyType<>(DataComponents.PROFILE, "SkullProfile");
   static final CraftMetaItem.ItemMetaKey SKULL_OWNER = new CraftMetaItem.ItemMetaKey("skull-owner");
   static final CraftMetaItem.ItemMetaKey BLOCK_ENTITY_TAG = new CraftMetaItem.ItemMetaKey("BlockEntityTag");
   static final CraftMetaItem.ItemMetaKeyType<Identifier> NOTE_BLOCK_SOUND = new CraftMetaItem.ItemMetaKeyType<>(
      DataComponents.NOTE_BLOCK_SOUND, "note_block_sound"
   );
   static final int MAX_OWNER_LENGTH = 16;
   private ResolvableProfile profile;
   private Identifier noteBlockSound;

   CraftMetaSkull(CraftMetaItem meta) {
      super(meta);
      if (meta instanceof CraftMetaSkull skullMeta) {
         this.setProfile(skullMeta.profile);
         this.noteBlockSound = skullMeta.noteBlockSound;
      }
   }

   CraftMetaSkull(DataComponentPatch tag, Set<DataComponentType<?>> extraHandledDcts) {
      super(tag, extraHandledDcts);
      getOrEmpty(tag, SKULL_PROFILE).ifPresent(this::setProfile);
      getOrEmpty(tag, NOTE_BLOCK_SOUND).ifPresent(noteBlockSound -> this.noteBlockSound = noteBlockSound);
   }

   CraftMetaSkull(Map<String, Object> map) {
      super(map);
      if (this.profile == null) {
         if (map.get(SKULL_OWNER.BUKKIT) instanceof PlayerProfile playerProfile) {
            this.setOwnerProfile(playerProfile);
         } else {
            this.setOwner(SerializableMeta.getString(map, SKULL_OWNER.BUKKIT, true));
         }
      }

      if (this.noteBlockSound == null) {
         Object object = map.get(NOTE_BLOCK_SOUND.BUKKIT);
         if (object != null) {
            this.setNoteBlockSound(NamespacedKey.fromString(object.toString()));
         }
      }
   }

   @Override
   void deserializeInternal(CompoundTag tag, Object context) {
      super.deserializeInternal(tag, context);
      tag.getCompound(SKULL_PROFILE.NBT).ifPresent(skullTag -> {
         skullTag.read("Id", UUIDUtil.STRING_CODEC).ifPresent(legacyId -> skullTag.store("Id", UUIDUtil.CODEC, legacyId));
         ResolvableProfile.CODEC.parse(NbtOps.INSTANCE, skullTag).result().ifPresent(this::setProfile);
      });
      tag.getCompound(BLOCK_ENTITY_TAG.NBT)
         .flatMap(blockEntityTag -> blockEntityTag.copy().getString(NOTE_BLOCK_SOUND.NBT))
         .ifPresent(noteBlockSound -> this.noteBlockSound = Identifier.tryParse(noteBlockSound));
   }

   private void setProfile(ResolvableProfile profile) {
      this.profile = profile;
   }

   @Override
   void applyToItem(CraftMetaItem.Applicator tag) {
      super.applyToItem(tag);
      if (this.hasOwner()) {
         tag.put(SKULL_PROFILE, this.profile);
         PlayerProfile ownerProfile = new CraftPlayerProfile(this.profile);
         if (ownerProfile.getTextures().isEmpty()) {
            ownerProfile.update().thenAcceptAsync(filledProfile -> {
               this.setOwnerProfile(filledProfile);
               tag.skullCallback(this.profile);
            }, ((CraftServer)Bukkit.getServer()).getServer());
         }
      }

      if (this.noteBlockSound != null) {
         tag.put(NOTE_BLOCK_SOUND, this.noteBlockSound);
      }
   }

   @Override
   boolean isEmpty() {
      return super.isEmpty() && this.isSkullEmpty();
   }

   boolean isSkullEmpty() {
      return this.profile == null && this.noteBlockSound == null;
   }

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
   public void setPlayerProfile(@Nullable PlayerProfile profile) {
      this.setProfile(profile == null ? null : com.destroystokyo.paper.profile.CraftPlayerProfile.asResolvableProfileCopy(profile));
   }

   @Nullable
   @Override
   public PlayerProfile getPlayerProfile() {
      return this.profile != null ? new com.destroystokyo.paper.profile.CraftPlayerProfile(this.profile) : null;
   }

   @Override
   public OfflinePlayer getOwningPlayer() {
      if (this.hasOwner()) {
         GameProfile gameProfile = this.profile.partialProfile();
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
   public boolean setOwner(String name) {
      if (name != null && name.length() > 16) {
         return false;
      }

      if (name == null) {
         this.setProfile(null);
      } else {
         ServerPlayer player = MinecraftServer.getServer().getPlayerList().getPlayerByName(name);
         this.setProfile(
            player != null
               ? ResolvableProfile.createResolved(player.getGameProfile())
               : new ResolvableProfile.Dynamic(Either.left(name), PlayerSkin.Patch.EMPTY)
         );
      }

      return true;
   }

   @Override
   public boolean setOwningPlayer(OfflinePlayer owner) {
      if (owner == null) {
         this.setProfile(null);
      } else if (owner instanceof CraftPlayer craftPlayer) {
         this.setProfile(ResolvableProfile.createResolved(craftPlayer.getProfile()));
      } else {
         this.setProfile(new ResolvableProfile.Dynamic(Either.right(owner.getUniqueId()), PlayerSkin.Patch.EMPTY));
      }

      return true;
   }

   @Deprecated
   @Override
   public PlayerProfile getOwnerProfile() {
      return !this.hasOwner() ? null : new CraftPlayerProfile(this.profile);
   }

   @Deprecated
   @Override
   public void setOwnerProfile(PlayerProfile profile) {
      if (profile instanceof SharedPlayerProfile sharedProfile) {
         this.setProfile(sharedProfile.buildResolvableProfile());
      } else {
         this.setProfile(null);
      }
   }

   @Override
   public void setNoteBlockSound(NamespacedKey noteBlockSound) {
      if (noteBlockSound == null) {
         this.noteBlockSound = null;
      } else {
         this.noteBlockSound = CraftNamespacedKey.toMinecraft(noteBlockSound);
      }
   }

   @Override
   public NamespacedKey getNoteBlockSound() {
      return this.noteBlockSound == null ? null : CraftNamespacedKey.fromMinecraft(this.noteBlockSound);
   }

   @Override
   int applyHash() {
      int original;
      int hash = original = super.applyHash();
      if (this.hasOwner()) {
         hash = 61 * hash + this.profile.hashCode();
      }

      if (this.noteBlockSound != null) {
         hash = 61 * hash + this.noteBlockSound.hashCode();
      }

      return original != hash ? CraftMetaSkull.class.hashCode() ^ hash : hash;
   }

   @Override
   boolean equalsCommon(CraftMetaItem meta) {
      if (!super.equalsCommon(meta)) {
         return false;
      } else {
         return !(meta instanceof CraftMetaSkull other)
            ? true
            : Objects.equals(this.profile, other.profile) && Objects.equals(this.noteBlockSound, other.noteBlockSound);
      }
   }

   @Override
   boolean notUncommon(CraftMetaItem meta) {
      return super.notUncommon(meta) && (meta instanceof CraftMetaSkull || this.isSkullEmpty());
   }

   @Override
   ImmutableMap.Builder<String, Object> serialize(ImmutableMap.Builder<String, Object> builder) {
      super.serialize(builder);
      if (this.hasOwner()) {
         builder.put(SKULL_OWNER.BUKKIT, new com.destroystokyo.paper.profile.CraftPlayerProfile(this.profile));
      }

      NamespacedKey noteBlockSound = this.getNoteBlockSound();
      if (noteBlockSound != null) {
         builder.put(NOTE_BLOCK_SOUND.BUKKIT, noteBlockSound.toString());
      }

      return builder;
   }
}
