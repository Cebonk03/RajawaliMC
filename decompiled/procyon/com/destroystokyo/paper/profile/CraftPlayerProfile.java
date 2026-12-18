// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.profile;

import com.google.common.collect.ForwardingMultimap;
import java.util.AbstractSet;
import java.util.Objects;
import org.bukkit.craftbukkit.configuration.ConfigSerializationUtil;
import java.util.List;
import org.bukkit.craftbukkit.profile.CraftProfileProperty;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.util.StringUtil;
import java.util.Iterator;
import com.mojang.authlib.yggdrasil.ProfileResult;
import java.util.Optional;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.concurrent.Executor;
import net.minecraft.util.Util;
import java.util.concurrent.CompletableFuture;
import org.apache.commons.lang3.StringUtils;
import net.minecraft.world.entity.player.PlayerSkin;
import com.mojang.datafixers.util.Either;
import org.jetbrains.annotations.NotNull;
import com.google.common.collect.Iterables;
import java.util.function.Consumer;
import java.util.Collection;
import javax.annotation.Nonnull;
import java.util.Set;
import javax.annotation.Nullable;
import org.bukkit.profile.PlayerTextures;
import org.bukkit.craftbukkit.profile.CraftPlayerTextures;
import java.util.function.Function;
import net.minecraft.world.item.component.ResolvableProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.properties.Property;
import com.google.common.collect.Multimap;
import io.papermc.paper.profile.MutablePropertyMap;
import com.google.common.base.Preconditions;
import net.minecraft.server.players.NameAndId;
import java.util.UUID;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import com.mojang.authlib.GameProfile;
import org.bukkit.configuration.serialization.SerializableAs;

@SerializableAs("PlayerProfile")
public class CraftPlayerProfile implements PlayerProfile, SharedPlayerProfile
{
    private boolean emptyName;
    private boolean emptyUUID;
    private GameProfile profile;
    private final PropertySet properties;
    
    public CraftPlayerProfile(final CraftPlayer player) {
        this(player.getHandle().getGameProfile());
    }
    
    public CraftPlayerProfile(final UUID id, final String name) {
        this.properties = new PropertySet();
        this.profile = createAuthLibProfile(id, name);
        this.emptyName = (name == null);
        this.emptyUUID = (id == null);
    }
    
    public CraftPlayerProfile(final NameAndId nameAndId) {
        this(nameAndId.id(), nameAndId.name());
    }
    
    public CraftPlayerProfile(final GameProfile profile) {
        this.properties = new PropertySet();
        Preconditions.checkArgument(profile != null, (Object)"GameProfile cannot be null!");
        this.profile = new GameProfile(profile.id(), profile.name(), new MutablePropertyMap(profile.properties()));
    }
    
    public CraftPlayerProfile(final ResolvableProfile resolvableProfile) {
        this(resolvableProfile.unpack().map((Function<? super GameProfile, ? extends UUID>)GameProfile::id, p -> p.id().orElse(null)), resolvableProfile.unpack().map((Function<? super GameProfile, ? extends String>)GameProfile::name, p -> p.name().orElse(null)));
        copyProfileProperties(resolvableProfile.partialProfile(), this.profile);
    }
    
    @Override
    public boolean hasProperty(final String property) {
        return this.profile.properties().containsKey(property);
    }
    
    @Override
    public void setProperty(final ProfileProperty property) {
        final String name = property.getName();
        final PropertyMap properties = this.profile.properties();
        properties.removeAll(name);
        Preconditions.checkArgument(properties.size() < 16, (Object)"Cannot add more than 16 properties to a profile");
        properties.put(name, new Property(name, property.getValue(), property.getSignature()));
    }
    
    @Override
    public CraftPlayerTextures getTextures() {
        return new CraftPlayerTextures(this);
    }
    
    @Override
    public void setTextures(@Nullable final PlayerTextures textures) {
        if (textures == null) {
            this.removeProperty("textures");
        }
        else {
            final CraftPlayerTextures craftPlayerTextures = new CraftPlayerTextures(this);
            craftPlayerTextures.copyFrom(textures);
            craftPlayerTextures.rebuildPropertyIfDirty();
        }
    }
    
    public GameProfile getGameProfile() {
        return this.buildGameProfile();
    }
    
    public GameProfile getGameProfileUnsafe() {
        return this.profile;
    }
    
    @Nullable
    @Override
    public UUID getId() {
        return this.emptyUUID ? null : this.profile.id();
    }
    
    @Deprecated(forRemoval = true)
    @Override
    public UUID setId(@Nullable final UUID uuid) {
        final GameProfile previousProfile = this.profile;
        final UUID previousId = this.getId();
        copyProfileProperties(previousProfile, this.profile = createAuthLibProfile(uuid, previousProfile.name()));
        this.emptyUUID = (uuid == null);
        return previousId;
    }
    
    @Override
    public UUID getUniqueId() {
        return this.getId();
    }
    
    @Nullable
    @Override
    public String getName() {
        return this.emptyName ? null : this.profile.name();
    }
    
    @Deprecated(forRemoval = true)
    @Override
    public String setName(@Nullable final String name) {
        final GameProfile prev = this.profile;
        copyProfileProperties(prev, this.profile = createAuthLibProfile(prev.id(), name));
        this.emptyName = (name == null);
        return prev.name();
    }
    
    @Nonnull
    @Override
    public Set<ProfileProperty> getProperties() {
        return this.properties;
    }
    
    @Override
    public void setProperties(final Collection<ProfileProperty> properties) {
        properties.forEach(this::setProperty);
    }
    
    @Override
    public void clearProperties() {
        this.profile.properties().clear();
    }
    
    @Override
    public boolean removeProperty(final String property) {
        return !((ForwardingMultimap<K, Property>)this.profile.properties()).removeAll(property).isEmpty();
    }
    
    @Nullable
    @Override
    public Property getProperty(final String property) {
        return Iterables.getFirst((Iterable<? extends Property>)((ForwardingMultimap<String, Object>)this.profile.properties()).get(property), (Property)null);
    }
    
    @Nullable
    @Override
    public void setProperty(@NotNull final String propertyName, @Nullable final Property property) {
        if (property != null) {
            this.setProperty(new ProfileProperty(propertyName, property.value(), property.signature()));
        }
        else {
            this.profile.properties().removeAll(propertyName);
        }
    }
    
    @NotNull
    @Override
    public GameProfile buildGameProfile() {
        return new GameProfile(this.profile.id(), this.profile.name(), new PropertyMap(this.profile.properties()));
    }
    
    @NotNull
    @Override
    public ResolvableProfile buildResolvableProfile() {
        if (this.emptyName != this.emptyUUID && this.properties.isEmpty()) {
            return new ResolvableProfile.Dynamic(this.emptyName ? Either.right(this.profile.id()) : Either.left(this.profile.name()), PlayerSkin.Patch.EMPTY);
        }
        return ResolvableProfile.createResolved(this.buildGameProfile());
    }
    
    @Override
    public CraftPlayerProfile clone() {
        final CraftPlayerProfile clone = new CraftPlayerProfile(this.getId(), this.getName());
        clone.setProperties(this.getProperties());
        return clone;
    }
    
    @Override
    public boolean isComplete() {
        return this.getId() != null && StringUtils.isNotBlank(this.getName());
    }
    
    @NotNull
    @Override
    public CompletableFuture<PlayerProfile> update() {
        return (CompletableFuture<PlayerProfile>)CompletableFuture.supplyAsync(() -> {
            final CraftPlayerProfile clone = this.clone();
            clone.complete(true);
            return clone;
        }, Util.nonCriticalIoPool());
    }
    
    @Override
    public boolean completeFromCache() {
        return this.completeFromCache(false, GlobalConfiguration.get().proxies.isProxyOnlineMode());
    }
    
    @Override
    public boolean completeFromCache(final boolean onlineMode) {
        return this.completeFromCache(false, onlineMode);
    }
    
    @Override
    public boolean completeFromCache(final boolean lookupUUID, final boolean onlineMode) {
        final MinecraftServer server = MinecraftServer.getServer();
        final String name = this.profile.name();
        if (this.getId() == null) {
            GameProfile profile;
            if (onlineMode) {
                profile = server.services().paper().filledProfileCache().getIfCached(name);
                if (profile == null && lookupUUID) {
                    final NameAndId nameAndId = server.services().nameToIdCache().get(name).orElse(null);
                    if (nameAndId != null) {
                        profile = nameAndId.toUncompletedGameProfile();
                    }
                }
            }
            else {
                profile = UUIDUtil.createOfflineProfile(name);
            }
            if (profile != null) {
                final GameProfile copy = new GameProfile(profile.id(), profile.name(), new MutablePropertyMap());
                copy.properties().putAll(profile.properties());
                copyProfileProperties(this.profile, copy);
                this.profile = copy;
                this.emptyUUID = false;
            }
        }
        if ((this.profile.name().isEmpty() || !this.hasTextures()) && this.getId() != null) {
            GameProfile profile = server.services().paper().filledProfileCache().getIfCached(this.profile.id());
            if (profile == null) {
                final Optional<NameAndId> nameAndId2 = server.services().nameToIdCache().get(this.profile.id());
                if (nameAndId2.isPresent()) {
                    profile = nameAndId2.get().toUncompletedGameProfile();
                }
            }
            if (profile != null) {
                if (this.profile.name().isEmpty()) {
                    final GameProfile copy = new GameProfile(profile.id(), profile.name(), new MutablePropertyMap());
                    copy.properties().putAll(profile.properties());
                    copyProfileProperties(this.profile, copy);
                    this.profile = copy;
                    this.emptyName = false;
                }
                else if (profile != this.profile) {
                    copyProfileProperties(profile, this.profile);
                }
            }
        }
        return this.isComplete();
    }
    
    @Override
    public boolean complete(final boolean textures) {
        return this.complete(textures, GlobalConfiguration.get().proxies.isProxyOnlineMode());
    }
    
    @Override
    public boolean complete(final boolean textures, final boolean onlineMode) {
        if (this.isComplete() && (!textures || this.hasTextures())) {
            return true;
        }
        final MinecraftServer server = MinecraftServer.getServer();
        final boolean isCompleteFromCache = this.completeFromCache(true, onlineMode);
        if (onlineMode && (!isCompleteFromCache || (textures && !this.hasTextures()))) {
            final ProfileResult result = server.services().sessionService().fetchProfile(this.profile.id(), true);
            if (result != null && result.profile() != null) {
                copyProfileProperties(result.profile(), this.profile, true);
            }
            if (this.isComplete()) {
                final GameProfile copy = new GameProfile(this.profile.id(), this.profile.name(), new PropertyMap(this.profile.properties()));
                server.services().paper().filledProfileCache().add(copy);
            }
        }
        return this.isComplete() && (!onlineMode || !textures || this.hasTextures());
    }
    
    private static void copyProfileProperties(final GameProfile source, final GameProfile target) {
        copyProfileProperties(source, target, false);
    }
    
    private static void copyProfileProperties(final GameProfile source, final GameProfile target, final boolean clearTarget) {
        if (source == target) {
            throw new IllegalArgumentException("Source and target profiles are the same (" + String.valueOf(source));
        }
        final PropertyMap sourceProperties = source.properties();
        final PropertyMap targetProperties = target.properties();
        if (clearTarget) {
            targetProperties.clear();
        }
        if (sourceProperties.isEmpty()) {
            return;
        }
        for (final Property property : ((ForwardingMultimap<K, Property>)sourceProperties).values()) {
            targetProperties.removeAll(property.name());
            targetProperties.put(property.name(), property);
        }
    }
    
    private static GameProfile createAuthLibProfile(final UUID uniqueId, final String name) {
        Preconditions.checkArgument(name == null || name.length() <= 16, (Object)"Name cannot be longer than 16 characters");
        Preconditions.checkArgument(name == null || StringUtil.isValidPlayerName(name), "The name of the profile contains invalid characters: %s", name);
        return new GameProfile((uniqueId != null) ? uniqueId : Util.NIL_UUID, (name != null) ? name : "", new MutablePropertyMap());
    }
    
    private static ProfileProperty toBukkit(final Property property) {
        return new ProfileProperty(property.name(), property.value(), property.signature());
    }
    
    public static PlayerProfile asBukkitCopy(final GameProfile gameProfile) {
        return new CraftPlayerProfile(gameProfile);
    }
    
    public static Property asAuthlib(final ProfileProperty property) {
        return new Property(property.getName(), property.getValue(), property.getSignature());
    }
    
    public static GameProfile asAuthlibCopy(final PlayerProfile profile) {
        final CraftPlayerProfile craft = (CraftPlayerProfile)profile;
        return craft.getGameProfile();
    }
    
    public static ResolvableProfile asResolvableProfileCopy(final PlayerProfile profile) {
        return ((SharedPlayerProfile)profile).buildResolvableProfile();
    }
    
    @NotNull
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> map = new LinkedHashMap<String, Object>();
        if (!this.emptyUUID) {
            map.put("uniqueId", this.getId().toString());
        }
        if (!this.emptyName) {
            map.put("name", this.getName());
        }
        if (!this.properties.isEmpty()) {
            final List<Object> propertiesData = new ArrayList<Object>();
            for (final ProfileProperty property : this.properties) {
                propertiesData.add(CraftProfileProperty.serialize(new Property(property.getName(), property.getValue(), property.getSignature())));
            }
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
                if (!(propertyData instanceof Map)) {
                    throw new IllegalArgumentException("Property data (" + String.valueOf(propertyData) + ") is not a valid Map");
                }
                final Property property = CraftProfileProperty.deserialize((Map<?, ?>)propertyData);
                profile.profile.properties().put(property.name(), property);
            }
        }
        return profile;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final CraftPlayerProfile that = (CraftPlayerProfile)o;
        return this.emptyName == that.emptyName && this.emptyUUID == that.emptyUUID && Objects.equals(this.profile, that.profile);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.emptyName, this.emptyUUID, this.profile);
    }
    
    @Override
    public String toString() {
        return "CraftPlayerProfile [uniqueId=" + String.valueOf(this.getId()) + ", name=" + this.getName() + ", properties=" + org.bukkit.craftbukkit.profile.CraftPlayerProfile.toString(this.profile.properties());
    }
    
    private class PropertySet extends AbstractSet<ProfileProperty>
    {
        @Nonnull
        @Override
        public Iterator<ProfileProperty> iterator() {
            return new ProfilePropertyIterator(((ForwardingMultimap<K, Property>)CraftPlayerProfile.this.profile.properties()).values().iterator());
        }
        
        @Override
        public int size() {
            return CraftPlayerProfile.this.profile.properties().size();
        }
        
        @Override
        public boolean add(final ProfileProperty property) {
            CraftPlayerProfile.this.setProperty(property);
            return true;
        }
        
        @Override
        public boolean addAll(final Collection<? extends ProfileProperty> c) {
            CraftPlayerProfile.this.setProperties((Collection<ProfileProperty>)c);
            return true;
        }
        
        @Override
        public boolean contains(final Object o) {
            return o instanceof ProfileProperty && CraftPlayerProfile.this.profile.properties().containsKey(((ProfileProperty)o).getName());
        }
        
        private class ProfilePropertyIterator implements Iterator<ProfileProperty>
        {
            private final Iterator<Property> iterator;
            
            ProfilePropertyIterator(final PropertySet set, final Iterator<Property> iterator) {
                this.iterator = iterator;
            }
            
            @Override
            public boolean hasNext() {
                return this.iterator.hasNext();
            }
            
            @Override
            public ProfileProperty next() {
                return CraftPlayerProfile.toBukkit(this.iterator.next());
            }
            
            @Override
            public void remove() {
                this.iterator.remove();
            }
        }
    }
}
