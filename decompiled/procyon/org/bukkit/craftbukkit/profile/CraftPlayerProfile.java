// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.profile;

import com.google.common.collect.ForwardingMultimap;
import java.util.Collection;
import com.destroystokyo.paper.profile.ProfileProperty;
import java.util.Set;
import org.bukkit.craftbukkit.configuration.ConfigSerializationUtil;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.entity.player.PlayerSkin;
import com.mojang.datafixers.util.Either;
import com.mojang.authlib.yggdrasil.ProfileResult;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.players.NameAndId;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import java.util.concurrent.Executor;
import java.util.concurrent.CompletableFuture;
import java.util.Objects;
import net.minecraft.util.Util;
import org.bukkit.profile.PlayerTextures;
import org.jetbrains.annotations.ApiStatus;
import com.google.common.collect.Multimap;
import java.util.function.Function;
import net.minecraft.world.item.component.ResolvableProfile;
import org.apache.commons.lang3.StringUtils;
import io.papermc.paper.profile.MutablePropertyMap;
import com.google.common.collect.Iterables;
import java.util.Iterator;
import com.mojang.authlib.properties.Property;
import net.minecraft.util.StringUtil;
import com.google.common.base.Preconditions;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import java.util.UUID;
import org.bukkit.configuration.serialization.SerializableAs;
import org.jspecify.annotations.NullMarked;
import com.destroystokyo.paper.profile.SharedPlayerProfile;
import org.bukkit.profile.PlayerProfile;

@NullMarked
@SerializableAs("PlayerProfile")
public final class CraftPlayerProfile implements PlayerProfile, SharedPlayerProfile, com.destroystokyo.paper.profile.PlayerProfile
{
    private final UUID uniqueId;
    private final String name;
    private final PropertyMap properties;
    private final CraftPlayerTextures textures;
    
    public static GameProfile validateSkullProfile(final GameProfile gameProfile) {
        final boolean isValidSkullProfile = gameProfile.name() != null || gameProfile.properties().containsKey("textures");
        Preconditions.checkArgument(isValidSkullProfile, (Object)"The skull profile is missing a name or textures!");
        Preconditions.checkArgument(gameProfile.name().length() <= 16, (Object)"The name of the profile is longer than 16 characters");
        Preconditions.checkArgument(StringUtil.isValidPlayerName(gameProfile.name()), "The name of the profile contains invalid characters: %s", gameProfile.name());
        final PropertyMap properties = gameProfile.properties();
        Preconditions.checkArgument(properties.size() <= 16, (Object)"The profile contains more than 16 properties");
        for (final Property property : ((ForwardingMultimap<K, Property>)properties).values()) {
            Preconditions.checkArgument(property.name().length() <= 64, (Object)"The name of a property is longer than 64 characters");
            Preconditions.checkArgument(property.value().length() <= 32767, (Object)"The value of a property is longer than 32767 characters");
            Preconditions.checkArgument(property.signature() == null || property.signature().length() <= 1024, (Object)"The signature of a property is longer than 1024 characters");
        }
        return gameProfile;
    }
    
    public static Property getProperty(final GameProfile profile, final String propertyName) {
        return Iterables.getFirst((Iterable<? extends Property>)((ForwardingMultimap<String, Object>)profile.properties()).get(propertyName), (Property)null);
    }
    
    private CraftPlayerProfile(final UUID uniqueId, final String name, final boolean applyPreconditions) {
        this.properties = new MutablePropertyMap();
        this.textures = new CraftPlayerTextures(this);
        if (applyPreconditions) {
            Preconditions.checkArgument(uniqueId != null || !StringUtils.isBlank(name), (Object)"uniqueId is null or name is blank");
        }
        Preconditions.checkArgument(name == null || name.length() <= 16, (Object)"The name of the profile is longer than 16 characters");
        Preconditions.checkArgument(name == null || StringUtil.isValidPlayerName(name), "The name of the profile contains invalid characters: %s", name);
        this.uniqueId = uniqueId;
        this.name = name;
    }
    
    public CraftPlayerProfile(final UUID uniqueId, final String name) {
        this(uniqueId, name, true);
    }
    
    @ApiStatus.Internal
    public CraftPlayerProfile(final ResolvableProfile resolvableProfile) {
        this(resolvableProfile.unpack().map((Function<? super GameProfile, ? extends UUID>)GameProfile::id, p -> p.id().orElse(null)), resolvableProfile.unpack().map((Function<? super GameProfile, ? extends String>)GameProfile::name, p -> p.name().orElse(null)), false);
        this.properties.putAll(resolvableProfile.partialProfile().properties());
    }
    
    public CraftPlayerProfile(final GameProfile gameProfile) {
        this(gameProfile.id(), gameProfile.name());
        this.properties.putAll(gameProfile.properties());
    }
    
    private CraftPlayerProfile(final CraftPlayerProfile other) {
        this(other.uniqueId, other.name);
        this.properties.putAll(other.properties);
        this.textures.copyFrom(other.textures);
    }
    
    @Override
    public UUID getUniqueId() {
        return Objects.equals(this.uniqueId, Util.NIL_UUID) ? null : this.uniqueId;
    }
    
    @Override
    public String getName() {
        return StringUtils.isBlank(this.name) ? null : this.name;
    }
    
    @Override
    public Property getProperty(final String propertyName) {
        return Iterables.getFirst((Iterable<? extends Property>)((ForwardingMultimap<String, Object>)this.properties).get(propertyName), (Property)null);
    }
    
    @Override
    public void setProperty(final String propertyName, final Property property) {
        this.removeProperty(propertyName);
        if (property != null) {
            Preconditions.checkArgument(this.properties.size() < 16, (Object)"The profile contains more than 16 properties");
            this.properties.put(property.name(), property);
        }
    }
    
    @Override
    public boolean removeProperty(final String propertyName) {
        return !((ForwardingMultimap<K, Property>)this.properties).removeAll(propertyName).isEmpty();
    }
    
    void rebuildDirtyProperties() {
        this.textures.rebuildPropertyIfDirty();
    }
    
    @Override
    public CraftPlayerTextures getTextures() {
        return this.textures;
    }
    
    @Override
    public void setTextures(final PlayerTextures textures) {
        if (textures == null) {
            this.textures.clear();
        }
        else {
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
        final DedicatedServer server = ((CraftServer)Bukkit.getServer()).getServer();
        GameProfile profile = this.buildGameProfile();
        if (profile.id().equals(Util.NIL_UUID)) {
            profile = server.services().nameToIdCache().get(profile.name()).map((Function<? super NameAndId, ? extends GameProfile>)NameAndId::toUncompletedGameProfile).orElse(profile);
        }
        if (!profile.id().equals(Util.NIL_UUID)) {
            final ProfileResult newProfile = server.services().sessionService().fetchProfile(profile.id(), true);
            if (newProfile != null) {
                profile = newProfile.profile();
            }
        }
        return new CraftPlayerProfile(profile);
    }
    
    @Override
    public ResolvableProfile buildResolvableProfile() {
        this.rebuildDirtyProperties();
        return (this.properties.isEmpty() && this.name == null != (this.uniqueId == null)) ? new ResolvableProfile.Dynamic((this.name == null) ? Either.right(this.uniqueId) : Either.left(this.name), PlayerSkin.Patch.EMPTY) : ResolvableProfile.createResolved(this.buildGameProfile());
    }
    
    @Override
    public GameProfile buildGameProfile() {
        this.rebuildDirtyProperties();
        return new GameProfile((this.uniqueId != null) ? this.uniqueId : Util.NIL_UUID, (this.name != null) ? this.name : "", new PropertyMap(this.properties));
    }
    
    @Override
    public String toString() {
        this.rebuildDirtyProperties();
        final StringBuilder builder = new StringBuilder();
        builder.append("CraftPlayerProfile [uniqueId=");
        builder.append(this.getUniqueId());
        builder.append(", name=");
        builder.append(this.getName());
        builder.append(", properties=");
        builder.append(toString(this.properties));
        builder.append("]");
        return builder.toString();
    }
    
    public static String toString(final PropertyMap propertyMap) {
        final StringBuilder builder = new StringBuilder();
        builder.append("{");
        propertyMap.asMap().forEach((propertyName, properties) -> {
            builder.append(propertyName);
            builder.append("=");
            builder.append(properties.stream().map((Function<? super Object, ?>)CraftProfileProperty::toString).collect((Collector<? super Object, ?, String>)Collectors.joining(",", "[", "]")));
            return;
        });
        builder.append("}");
        return builder.toString();
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof CraftPlayerProfile)) {
            return false;
        }
        final CraftPlayerProfile other = (CraftPlayerProfile)obj;
        if (!Objects.equals(this.uniqueId, other.uniqueId)) {
            return false;
        }
        if (!Objects.equals(this.name, other.name)) {
            return false;
        }
        this.rebuildDirtyProperties();
        other.rebuildDirtyProperties();
        return equals(this.properties, other.properties);
    }
    
    private static boolean equals(final PropertyMap propertyMap, final PropertyMap other) {
        if (propertyMap.size() != other.size()) {
            return false;
        }
        final Iterator<Property> iterator1 = ((ForwardingMultimap<K, Property>)propertyMap).values().iterator();
        final Iterator<Property> iterator2 = ((ForwardingMultimap<K, Property>)other).values().iterator();
        while (iterator1.hasNext()) {
            if (!iterator2.hasNext()) {
                return false;
            }
            final Property property1 = iterator1.next();
            final Property property2 = iterator2.next();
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
        result = 31 * result + hashCode(this.properties);
        return result;
    }
    
    private static int hashCode(final PropertyMap propertyMap) {
        int result = 1;
        for (final Property property : ((ForwardingMultimap<K, Property>)propertyMap).values()) {
            result = 31 * result + CraftProfileProperty.hashCode(property);
        }
        return result;
    }
    
    @Override
    public CraftPlayerProfile clone() {
        return new CraftPlayerProfile(this);
    }
    
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> map = new LinkedHashMap<String, Object>();
        if (this.uniqueId != null) {
            map.put("uniqueId", this.uniqueId.toString());
        }
        if (this.name != null) {
            map.put("name", this.getName());
        }
        this.rebuildDirtyProperties();
        if (!this.properties.isEmpty()) {
            final List<Object> propertiesData = new ArrayList<Object>();
            this.properties.forEach((propertyName, property) -> propertiesData.add(CraftProfileProperty.serialize(property)));
            map.put("properties", propertiesData);
        }
        return map;
    }
    
    public static CraftPlayerProfile deserialize(final Map<String, Object> map) {
        final UUID uniqueId = ConfigSerializationUtil.getUuid(map, "uniqueId", true);
        final String name = ConfigSerializationUtil.getString(map, "name", true);
        final CraftPlayerProfile profile = new CraftPlayerProfile(uniqueId, name);
        if (map.containsKey("properties")) {
            for (final Object propertyData : map.get("properties")) {
                Preconditions.checkArgument(propertyData instanceof Map, "Property data (%s) is not a valid Map", propertyData);
                final Property property = CraftProfileProperty.deserialize((Map<?, ?>)propertyData);
                profile.properties.put(property.name(), property);
            }
        }
        return profile;
    }
    
    @Override
    public String setName(final String name) {
        throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
    }
    
    @Override
    public UUID getId() {
        throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
    }
    
    @Override
    public UUID setId(final UUID uuid) {
        throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
    }
    
    @Override
    public Set<ProfileProperty> getProperties() {
        throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
    }
    
    @Override
    public boolean hasProperty(final String property) {
        throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
    }
    
    @Override
    public void setProperty(final ProfileProperty property) {
        throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
    }
    
    @Override
    public void setProperties(final Collection<ProfileProperty> properties) {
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
    public boolean completeFromCache(final boolean onlineMode) {
        throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
    }
    
    @Override
    public boolean completeFromCache(final boolean lookupUUID, final boolean onlineMode) {
        throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
    }
    
    @Override
    public boolean complete(final boolean textures) {
        throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
    }
    
    @Override
    public boolean complete(final boolean textures, final boolean onlineMode) {
        throw new UnsupportedOperationException("Do not cast to com.destroystokyo.paper.profile.PlayerProfile");
    }
}
