/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.profile;

import com.destroystokyo.paper.profile.ProfileProperty;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import org.bukkit.profile.PlayerTextures;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface PlayerProfile
extends org.bukkit.profile.PlayerProfile,
PlayerHeadObjectContents.SkinSource {
    @Override
    public @Nullable String getName();

    @Deprecated(forRemoval=true, since="1.18.1")
    public String setName(@Nullable String var1);

    public @Nullable UUID getId();

    @Deprecated(forRemoval=true, since="1.18.1")
    public @Nullable UUID setId(@Nullable UUID var1);

    @Override
    public PlayerTextures getTextures();

    @Override
    public void setTextures(@Nullable PlayerTextures var1);

    public Set<ProfileProperty> getProperties();

    public boolean hasProperty(@Nullable String var1);

    public void setProperty(ProfileProperty var1);

    public void setProperties(Collection<ProfileProperty> var1);

    public boolean removeProperty(@Nullable String var1);

    default public boolean removeProperty(ProfileProperty property) {
        return this.removeProperty(property.getName());
    }

    default public boolean removeProperties(Collection<ProfileProperty> properties) {
        boolean removed = false;
        for (ProfileProperty property : properties) {
            if (!this.removeProperty(property)) continue;
            removed = true;
        }
        return removed;
    }

    public void clearProperties();

    @Override
    public boolean isComplete();

    public boolean completeFromCache();

    public boolean completeFromCache(boolean var1);

    public boolean completeFromCache(boolean var1, boolean var2);

    default public boolean complete() {
        return this.complete(true);
    }

    public boolean complete(boolean var1);

    public boolean complete(boolean var1, boolean var2);

    public CompletableFuture<PlayerProfile> update();

    default public boolean hasTextures() {
        return this.hasProperty("textures");
    }

    @Override
    public PlayerProfile clone();

    @Override
    default public void applySkinToPlayerHeadContents(PlayerHeadObjectContents.Builder builder) {
        if (this.getProperties().isEmpty() && this.getName() != null != (this.getId() != null)) {
            if (this.getId() != null) {
                builder.id(this.getId());
            } else {
                builder.name(this.getName());
            }
            return;
        }
        builder.id(this.getId()).name(this.getName()).profileProperties(this.getProperties().stream().map(prop -> PlayerHeadObjectContents.property(prop.getName(), prop.getValue(), prop.getSignature())).toList());
    }
}

