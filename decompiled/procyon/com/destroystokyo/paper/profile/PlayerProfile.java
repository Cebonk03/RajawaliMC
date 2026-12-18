// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.profile;

import java.util.concurrent.CompletableFuture;
import java.util.Iterator;
import java.util.Collection;
import java.util.Set;
import org.bukkit.profile.PlayerTextures;
import java.util.UUID;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;

@NullMarked
public interface PlayerProfile extends org.bukkit.profile.PlayerProfile, PlayerHeadObjectContents.SkinSource
{
    String getName();
    
    @Deprecated(forRemoval = true, since = "1.18.1")
    String setName(final String p0);
    
    UUID getId();
    
    @Deprecated(forRemoval = true, since = "1.18.1")
    UUID setId(final UUID p0);
    
    PlayerTextures getTextures();
    
    void setTextures(final PlayerTextures p0);
    
    Set<ProfileProperty> getProperties();
    
    boolean hasProperty(final String p0);
    
    void setProperty(final ProfileProperty p0);
    
    void setProperties(final Collection<ProfileProperty> p0);
    
    boolean removeProperty(final String p0);
    
    default boolean removeProperty(final ProfileProperty property) {
        return this.removeProperty(property.getName());
    }
    
    default boolean removeProperties(final Collection<ProfileProperty> properties) {
        boolean removed = false;
        for (final ProfileProperty property : properties) {
            if (this.removeProperty(property)) {
                removed = true;
            }
        }
        return removed;
    }
    
    void clearProperties();
    
    boolean isComplete();
    
    boolean completeFromCache();
    
    boolean completeFromCache(final boolean p0);
    
    boolean completeFromCache(final boolean p0, final boolean p1);
    
    default boolean complete() {
        return this.complete(true);
    }
    
    boolean complete(final boolean p0);
    
    boolean complete(final boolean p0, final boolean p1);
    
    CompletableFuture<PlayerProfile> update();
    
    default boolean hasTextures() {
        return this.hasProperty("textures");
    }
    
    PlayerProfile clone();
    
    default void applySkinToPlayerHeadContents(final PlayerHeadObjectContents.Builder builder) {
        if (this.getProperties().isEmpty() && this.getName() != null != (this.getId() != null)) {
            if (this.getId() != null) {
                builder.id(this.getId());
            }
            else {
                builder.name(this.getName());
            }
            return;
        }
        builder.id(this.getId()).name(this.getName()).profileProperties((Collection<PlayerHeadObjectContents.ProfileProperty>)this.getProperties().stream().map(prop -> PlayerHeadObjectContents.property(prop.getName(), prop.getValue(), prop.getSignature())).toList());
    }
}
