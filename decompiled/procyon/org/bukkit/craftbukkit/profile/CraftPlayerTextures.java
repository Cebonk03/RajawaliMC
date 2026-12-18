// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.profile;

import com.google.gson.JsonPrimitive;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import org.bukkit.craftbukkit.util.JsonHelper;
import com.mojang.authlib.properties.Property;
import java.util.Objects;
import java.util.Locale;
import java.net.MalformedURLException;
import java.net.URI;
import com.google.common.base.Preconditions;
import java.net.URL;
import com.google.gson.JsonObject;
import com.destroystokyo.paper.profile.SharedPlayerProfile;
import org.jspecify.annotations.NullMarked;
import org.bukkit.profile.PlayerTextures;

@NullMarked
public final class CraftPlayerTextures implements PlayerTextures
{
    static final String PROPERTY_NAME = "textures";
    private static final String MINECRAFT_HOST = "textures.minecraft.net";
    private static final String MINECRAFT_PATH = "/texture/";
    private final SharedPlayerProfile profile;
    private boolean loaded;
    private JsonObject data;
    private long timestamp;
    private URL skin;
    private SkinModel skinModel;
    private URL cape;
    private boolean dirty;
    
    private static void validateTextureUrl(final URL url) {
        if (url == null) {
            return;
        }
        Preconditions.checkArgument(url.getHost().equals("textures.minecraft.net"), "Expected host '%s' but got '%s'", "textures.minecraft.net", url.getHost());
        Preconditions.checkArgument(url.getPath().startsWith("/texture/"), "Expected path starting with '%s' but got '%s", "/texture/", url.getPath());
    }
    
    private static URL parseUrl(final String urlString) {
        if (urlString == null) {
            return null;
        }
        try {
            return URI.create(urlString).toURL();
        }
        catch (final IllegalArgumentException | MalformedURLException e) {
            return null;
        }
    }
    
    private static SkinModel parseSkinModel(final String skinModelName) {
        if (skinModelName == null) {
            return null;
        }
        try {
            return SkinModel.valueOf(skinModelName.toUpperCase(Locale.ROOT));
        }
        catch (final IllegalArgumentException e) {
            return null;
        }
    }
    
    public CraftPlayerTextures(final SharedPlayerProfile profile) {
        this.loaded = false;
        this.skinModel = SkinModel.CLASSIC;
        this.dirty = false;
        this.profile = profile;
    }
    
    public void copyFrom(final PlayerTextures other) {
        if (other == this) {
            return;
        }
        Preconditions.checkArgument(other instanceof CraftPlayerTextures, "Expecting CraftPlayerTextures, got %s", other.getClass().getName());
        final CraftPlayerTextures otherTextures = (CraftPlayerTextures)other;
        this.clear();
        final Property texturesProperty = otherTextures.getProperty();
        this.profile.setProperty("textures", texturesProperty);
        if (texturesProperty != null && (!Objects.equals(this.profile.getUniqueId(), otherTextures.profile.getUniqueId()) || !Objects.equals(this.profile.getName(), otherTextures.profile.getName()))) {
            this.ensureLoaded();
            this.markDirty();
            this.rebuildPropertyIfDirty();
        }
    }
    
    private void ensureLoaded() {
        if (this.loaded) {
            return;
        }
        this.loaded = true;
        final Property property = this.getProperty();
        if (property == null) {
            return;
        }
        this.data = CraftProfileProperty.decodePropertyValue(property.value());
        if (this.data != null) {
            final JsonObject texturesMap = JsonHelper.getObjectOrNull(this.data, "textures");
            this.loadSkin(texturesMap);
            this.loadCape(texturesMap);
            this.loadTimestamp();
        }
    }
    
    private void loadSkin(final JsonObject texturesMap) {
        if (texturesMap == null) {
            return;
        }
        final JsonObject texture = JsonHelper.getObjectOrNull(texturesMap, MinecraftProfileTexture.Type.SKIN.name());
        if (texture == null) {
            return;
        }
        final String skinUrlString = JsonHelper.getStringOrNull(texture, "url");
        this.skin = parseUrl(skinUrlString);
        this.skinModel = loadSkinModel(texture);
        if (this.skinModel == null && this.skin != null) {
            this.skinModel = SkinModel.CLASSIC;
        }
    }
    
    private static SkinModel loadSkinModel(final JsonObject texture) {
        if (texture == null) {
            return null;
        }
        final JsonObject metadata = JsonHelper.getObjectOrNull(texture, "metadata");
        if (metadata == null) {
            return null;
        }
        final String skinModelName = JsonHelper.getStringOrNull(metadata, "model");
        return parseSkinModel(skinModelName);
    }
    
    private void loadCape(final JsonObject texturesMap) {
        if (texturesMap == null) {
            return;
        }
        final JsonObject texture = JsonHelper.getObjectOrNull(texturesMap, MinecraftProfileTexture.Type.CAPE.name());
        if (texture == null) {
            return;
        }
        final String skinUrlString = JsonHelper.getStringOrNull(texture, "url");
        this.cape = parseUrl(skinUrlString);
    }
    
    private void loadTimestamp() {
        if (this.data == null) {
            return;
        }
        final JsonPrimitive timestamp = JsonHelper.getPrimitiveOrNull(this.data, "timestamp");
        if (timestamp == null) {
            return;
        }
        try {
            this.timestamp = timestamp.getAsLong();
        }
        catch (final NumberFormatException ex) {}
    }
    
    private void markDirty() {
        this.dirty = true;
        this.data = null;
        this.timestamp = 0L;
    }
    
    @Override
    public boolean isEmpty() {
        this.ensureLoaded();
        return this.skin == null && this.cape == null;
    }
    
    @Override
    public void clear() {
        this.profile.removeProperty("textures");
        this.loaded = false;
        this.data = null;
        this.timestamp = 0L;
        this.skin = null;
        this.skinModel = SkinModel.CLASSIC;
        this.cape = null;
        this.dirty = false;
    }
    
    @Override
    public URL getSkin() {
        this.ensureLoaded();
        return this.skin;
    }
    
    @Override
    public void setSkin(final URL skinUrl) {
        this.setSkin(skinUrl, SkinModel.CLASSIC);
    }
    
    @Override
    public void setSkin(final URL skinUrl, SkinModel skinModel) {
        validateTextureUrl(skinUrl);
        if (skinModel == null) {
            skinModel = SkinModel.CLASSIC;
        }
        if (Objects.equals(this.getSkin(), skinUrl) && Objects.equals(this.getSkinModel(), skinModel)) {
            return;
        }
        this.skinModel = (((this.skin = skinUrl) != null) ? skinModel : SkinModel.CLASSIC);
        this.markDirty();
    }
    
    @Override
    public SkinModel getSkinModel() {
        this.ensureLoaded();
        return this.skinModel;
    }
    
    @Override
    public URL getCape() {
        this.ensureLoaded();
        return this.cape;
    }
    
    @Override
    public void setCape(final URL capeUrl) {
        validateTextureUrl(capeUrl);
        if (Objects.equals(this.getCape(), capeUrl)) {
            return;
        }
        this.cape = capeUrl;
        this.markDirty();
    }
    
    @Override
    public long getTimestamp() {
        this.ensureLoaded();
        return this.timestamp;
    }
    
    @Override
    public boolean isSigned() {
        if (this.dirty) {
            return false;
        }
        final Property property = this.getProperty();
        return property != null && CraftProfileProperty.hasValidSignature(property);
    }
    
    Property getProperty() {
        this.rebuildPropertyIfDirty();
        return this.profile.getProperty("textures");
    }
    
    public void rebuildPropertyIfDirty() {
        if (!this.dirty) {
            return;
        }
        this.dirty = false;
        if (this.isEmpty()) {
            this.profile.removeProperty("textures");
            return;
        }
        final JsonObject propertyData = new JsonObject();
        if (this.skin != null) {
            final JsonObject texturesMap = JsonHelper.getOrCreateObject(propertyData, "textures");
            final JsonObject skinTexture = JsonHelper.getOrCreateObject(texturesMap, MinecraftProfileTexture.Type.SKIN.name());
            skinTexture.addProperty("url", this.skin.toExternalForm());
            if (this.skinModel != SkinModel.CLASSIC) {
                final JsonObject metadata = JsonHelper.getOrCreateObject(skinTexture, "metadata");
                metadata.addProperty("model", this.skinModel.name().toLowerCase(Locale.ROOT));
            }
        }
        if (this.cape != null) {
            final JsonObject texturesMap = JsonHelper.getOrCreateObject(propertyData, "textures");
            final JsonObject skinTexture = JsonHelper.getOrCreateObject(texturesMap, MinecraftProfileTexture.Type.CAPE.name());
            skinTexture.addProperty("url", this.cape.toExternalForm());
        }
        this.data = propertyData;
        final String encodedTexturesData = CraftProfileProperty.encodePropertyValue(propertyData, CraftProfileProperty.JsonFormatter.COMPACT);
        final Property property = new Property("textures", encodedTexturesData);
        this.profile.setProperty("textures", property);
    }
    
    private JsonObject getData() {
        this.ensureLoaded();
        this.rebuildPropertyIfDirty();
        return this.data;
    }
    
    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder();
        builder.append("CraftPlayerTextures [data=");
        builder.append(this.getData());
        builder.append("]");
        return builder.toString();
    }
    
    @Override
    public int hashCode() {
        final Property property = this.getProperty();
        return (property == null) ? 0 : CraftProfileProperty.hashCode(property);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof CraftPlayerTextures)) {
            return false;
        }
        final CraftPlayerTextures other = (CraftPlayerTextures)obj;
        final Property property = this.getProperty();
        final Property otherProperty = other.getProperty();
        return CraftProfileProperty.equals(property, otherProperty);
    }
}
