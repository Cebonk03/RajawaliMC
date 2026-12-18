package org.bukkit.craftbukkit.profile;

import com.destroystokyo.paper.profile.ProfileProperty;
import com.destroystokyo.paper.profile.SharedPlayerProfile;
import com.google.common.base.Preconditions;
import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.datafixers.util.Either;
import io.papermc.paper.profile.MutablePropertyMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.configuration.ConfigSerializationUtil;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@SerializableAs("PlayerProfile")
public final class CraftPlayerProfile implements PlayerProfile, SharedPlayerProfile, com.destroystokyo.paper.profile.PlayerProfile {
   private final @Nullable UUID uniqueId;
   private final @Nullable String name;
   private final PropertyMap properties = new MutablePropertyMap();
   private final CraftPlayerTextures textures = new CraftPlayerTextures(this);

   public static GameProfile validateSkullProfile(GameProfile gameProfile) {
      boolean isValidSkullProfile = gameProfile.name() != null || gameProfile.properties().containsKey("textures");
      Preconditions.checkArgument(isValidSkullProfile, "The skull profile is missing a name or textures!");
      Preconditions.checkArgument(gameProfile.name().length() <= 16, "The name of the profile is longer than 16 characters");
      Preconditions.checkArgument(
         StringUtil.isValidPlayerName(gameProfile.name()), "The name of the profile contains invalid characters: %s", gameProfile.name()
      );
      PropertyMap properties = gameProfile.properties();
      Preconditions.checkArgument(properties.size() <= 16, "The profile contains more than 16 properties");

      for (Property property : properties.values()) {
         Preconditions.checkArgument(property.name().length() <= 64, "The name of a property is longer than 64 characters");
         Preconditions.checkArgument(property.value().length() <= 32767, "The value of a property is longer than 32767 characters");
         Preconditions.checkArgument(
            property.signature() == null || property.signature().length() <= 1024, "The signature of a property is longer than 1024 characters"
         );
      }

      return gameProfile;
   }

   public static @Nullable Property getProperty(GameProfile profile, String propertyName) {
      return Iterables.getFirst(profile.properties().get(propertyName), null);
   }

   private CraftPlayerProfile(@Nullable UUID uniqueId, @Nullable String name, boolean applyPreconditions) {
      if (applyPreconditions) {
         Preconditions.checkArgument(uniqueId != null || !StringUtils.isBlank(name), "uniqueId is null or name is blank");
      }

      Preconditions.checkArgument(name == null || name.length() <= 16, "The name of the profile is longer than 16 characters");
      Preconditions.checkArgument(name == null || StringUtil.isValidPlayerName(name), "The name of the profile contains invalid characters: %s", name);
      this.uniqueId = uniqueId;
      this.name = name;
   }

   public CraftPlayerProfile(@Nullable UUID uniqueId, @Nullable String name) {
      this(uniqueId, name, true);
   }

   @Internal
   public CraftPlayerProfile(ResolvableProfile resolvableProfile) {
      this(
         resolvableProfile.unpack().map(GameProfile::id, p -> p.id().orElse(null)),
         resolvableProfile.unpack().map(GameProfile::name, p -> p.name().orElse(null)),
         false
      );
      this.properties.putAll(resolvableProfile.partialProfile().properties());
   }

   public CraftPlayerProfile(GameProfile gameProfile) {
      this(gameProfile.id(), gameProfile.name());
      this.properties.putAll(gameProfile.properties());
   }

   private CraftPlayerProfile(CraftPlayerProfile other) {
      this(other.uniqueId, other.name);
      this.properties.putAll(other.properties);
      this.textures.copyFrom(other.textures);
   }

   @Override
   public @Nullable UUID getUniqueId() {
      return Objects.equals(this.uniqueId, Util.NIL_UUID) ? null : this.uniqueId;
   }

   @Override
   public @Nullable String getName() {
      return StringUtils.isBlank(this.name) ? null : this.name;
   }

   @Override
   public @Nullable Property getProperty(String propertyName) {
      return Iterables.getFirst(this.properties.get(propertyName), null);
   }

   @Override
   public void setProperty(String propertyName, @Nullable Property property) {
      this.removeProperty(propertyName);
      if (property != null) {
         Preconditions.checkArgument(this.properties.size() < 16, "The profile contains more than 16 properties");
         this.properties.put(property.name(), property);
      }
   }

   @Override
   public boolean removeProperty(String propertyName) {
      return !this.properties.removeAll(propertyName).isEmpty();
   }

   void rebuildDirtyProperties() {
      this.textures.rebuildPropertyIfDirty();
   }

   public CraftPlayerTextures getTextures() {
      return this.textures;
   }

   @Override
   public void setTextures(@Nullable PlayerTextures textures) {
      if (textures == null) {
         this.textures.clear();
      } else {
         this.textures.copyFrom(textures);
      }
   }

   @Override
   public boolean isComplete() {
      return this.getUniqueId() != null && this.getName() != null && !this.textures.isEmpty();
   }

   @Override
   public CompletableFuture update() {
      return CompletableFuture.supplyAsync(this::getUpdatedProfile, Util.nonCriticalIoPool());
   }

   private CraftPlayerProfile getUpdatedProfile() {
      DedicatedServer server = ((CraftServer)Bukkit.getServer()).getServer();
      GameProfile profile = this.buildGameProfile();
      if (profile.id().equals(Util.NIL_UUID)) {
         profile = server.services().nameToIdCache().get(profile.name()).map(NameAndId::toUncompletedGameProfile).orElse(profile);
      }

      if (!profile.id().equals(Util.NIL_UUID)) {
         ProfileResult newProfile = server.services().sessionService().fetchProfile(profile.id(), true);
         if (newProfile != null) {
            profile = newProfile.profile();
         }
      }

      return new CraftPlayerProfile(profile);
   }

   @Override
   public ResolvableProfile buildResolvableProfile() {
      this.rebuildDirtyProperties();
      return this.properties.isEmpty() && this.name == null != (this.uniqueId == null)
         ? new ResolvableProfile.Dynamic(this.name == null ? Either.right(this.uniqueId) : Either.left(this.name), PlayerSkin.Patch.EMPTY)
         : ResolvableProfile.createResolved(this.buildGameProfile());
   }

   @Override
   public GameProfile buildGameProfile() {
      this.rebuildDirtyProperties();
      return new GameProfile(this.uniqueId != null ? this.uniqueId : Util.NIL_UUID, this.name != null ? this.name : "", new PropertyMap(this.properties));
   }

   @Override
   public String toString() {
      this.rebuildDirtyProperties();
      StringBuilder builder = new StringBuilder();
      builder.append("CraftPlayerProfile [uniqueId=");
      builder.append(this.getUniqueId());
      builder.append(", name=");
      builder.append(this.getName());
      builder.append(", properties=");
      builder.append(toString(this.properties));
      builder.append("]");
      return builder.toString();
   }

   public static String toString(PropertyMap propertyMap) {
      StringBuilder builder = new StringBuilder();
      builder.append("{");
      propertyMap.asMap().forEach((propertyName, properties) -> {
         builder.append(propertyName);
         builder.append("=");
         builder.append(properties.stream().map(CraftProfileProperty::toString).collect(Collectors.joining(",", "[", "]")));
      });
      builder.append("}");
      return builder.toString();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (obj instanceof CraftPlayerProfile other) {
         if (!Objects.equals(this.uniqueId, other.uniqueId)) {
            return false;
         }

         if (!Objects.equals(this.name, other.name)) {
            return false;
         }

         this.rebuildDirtyProperties();
         other.rebuildDirtyProperties();
         return equals(this.properties, other.properties);
      } else {
         return false;
      }
   }

   private static boolean equals(PropertyMap propertyMap, PropertyMap other) {
      if (propertyMap.size() != other.size()) {
         return false;
      }

      Iterator<Property> iterator1 = propertyMap.values().iterator();
      Iterator<Property> iterator2 = other.values().iterator();

      while (iterator1.hasNext()) {
         if (!iterator2.hasNext()) {
            return false;
         }

         Property property1 = iterator1.next();
         Property property2 = iterator2.next();
         if (!CraftProfileProperty.equals(property1, property2)) {
            return false;
         }
      }

      return !iterator2.hasNext();
   }

   @Override
   public int hashCode() {
      this.rebuildDirtyProperties();
      int result = 1;
      result = 31 * result + Objects.hashCode(this.uniqueId);
      result = 31 * result + Objects.hashCode(this.name);
      return 31 * result + hashCode(this.properties);
   }

   private static int hashCode(PropertyMap propertyMap) {
      int result = 1;

      for (Property property : propertyMap.values()) {
         result = 31 * result + CraftProfileProperty.hashCode(property);
      }

      return result;
   }

   public CraftPlayerProfile clone() {
      return new CraftPlayerProfile(this);
   }

   @Override
   public Map<String, Object> serialize() {
      Map<String, Object> map = new LinkedHashMap<>();
      if (this.uniqueId != null) {
         map.put("uniqueId", this.uniqueId.toString());
      }

      if (this.name != null) {
         map.put("name", this.getName());
      }

      this.rebuildDirtyProperties();
      if (!this.properties.isEmpty()) {
         List<Object> propertiesData = new ArrayList<>();
         this.properties.forEach((propertyName, property) -> propertiesData.add(CraftProfileProperty.serialize(property)));
         map.put("properties", propertiesData);
      }

      return map;
   }

   public static CraftPlayerProfile deserialize(Map<String, Object> map) {
      UUID uniqueId = ConfigSerializationUtil.getUuid(map, "uniqueId", true);
      String name = ConfigSerializationUtil.getString(map, "name", true);
      CraftPlayerProfile profile = new CraftPlayerProfile(uniqueId, name);
      if (map.containsKey("properties")) {
         for (Object propertyData : (List)map.get("properties")) {
            Preconditions.checkArgument(propertyData instanceof Map, "Property data (%s) is not a valid Map", propertyData);
            Property property = CraftProfileProperty.deserialize((Map<?, ?>)propertyData);
            profile.properties.put(property.name(), property);
         }
      }

      return profile;
   }

   @Override
   public String setName(String name) {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public UUID getId() {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public UUID setId(UUID uuid) {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public Set<ProfileProperty> getProperties() {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public boolean hasProperty(String property) {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public void setProperty(ProfileProperty property) {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public void setProperties(Collection<ProfileProperty> properties) {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public void clearProperties() {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public boolean completeFromCache() {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public boolean completeFromCache(boolean onlineMode) {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public boolean completeFromCache(boolean lookupUUID, boolean onlineMode) {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public boolean complete(boolean textures) {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }

   @Override
   public boolean complete(boolean textures, boolean onlineMode) {
      throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
   }
}
