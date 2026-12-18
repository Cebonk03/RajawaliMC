// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import com.google.common.collect.ForwardingMultimap;
import com.google.common.collect.Multimap;
import com.mojang.datafixers.util.Either;
import java.util.function.Consumer;
import net.minecraft.util.StringUtil;
import com.google.common.base.Preconditions;
import io.papermc.paper.profile.MutablePropertyMap;
import java.util.Optional;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.bukkit.profile.PlayerTextures;
import com.mojang.authlib.properties.Property;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.core.ClientAsset;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import net.minecraft.server.MinecraftServer;
import java.util.concurrent.CompletableFuture;
import io.papermc.paper.util.MCUtil;
import com.mojang.authlib.properties.PropertyMap;
import com.destroystokyo.paper.profile.ProfileProperty;
import java.util.Collection;
import java.util.function.Function;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import com.destroystokyo.paper.profile.SharedPlayerProfile;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.craftbukkit.util.Handleable;

record PaperResolvableProfile(net.minecraft.world.item.component.ResolvableProfile impl) implements ResolvableProfile, Handleable<net.minecraft.world.item.component.ResolvableProfile> {
    static PaperResolvableProfile toApi(final PlayerProfile profile) {
        return new PaperResolvableProfile(((SharedPlayerProfile)profile).buildResolvableProfile());
    }
    
    @Override
    public net.minecraft.world.item.component.ResolvableProfile getHandle() {
        return this.impl;
    }
    
    @Override
    public UUID uuid() {
        return this.impl.unpack().map((Function<? super GameProfile, ? extends UUID>)GameProfile::id, p -> p.id().orElse(null));
    }
    
    @Override
    public String name() {
        return this.impl.unpack().map((Function<? super GameProfile, ? extends String>)GameProfile::name, p -> p.name().orElse(null));
    }
    
    @Override
    public Collection<ProfileProperty> properties() {
        return MCUtil.transformUnmodifiable(((ForwardingMultimap<K, ?>)this.impl.unpack().map((Function<? super GameProfile, ? extends PropertyMap>)GameProfile::properties, (Function<? super net.minecraft.world.item.component.ResolvableProfile.Partial, ? extends PropertyMap>)net.minecraft.world.item.component.ResolvableProfile.Partial::properties)).values(), input -> new ProfileProperty(input.name(), input.value(), input.signature()));
    }
    
    @Override
    public boolean dynamic() {
        return this.impl instanceof net.minecraft.world.item.component.ResolvableProfile.Dynamic;
    }
    
    @Override
    public CompletableFuture<PlayerProfile> resolve() {
        return this.impl.resolveProfile(MinecraftServer.getServer().services().profileResolver()).thenApply((Function<? super GameProfile, ? extends PlayerProfile>)CraftPlayerProfile::asBukkitCopy);
    }
    
    @Override
    public SkinPatch skinPatch() {
        return PaperSkinPatch.asPaper(this.getHandle().skinPatch());
    }
    
    @Override
    public void applySkinToPlayerHeadContents(final PlayerHeadObjectContents.Builder builder) {
        if (this.dynamic()) {
            if (this.uuid() != null) {
                builder.id(this.uuid());
            }
            else {
                builder.name(this.name());
            }
            return;
        }
        builder.id(this.uuid()).name(this.name()).profileProperties((Collection<PlayerHeadObjectContents.ProfileProperty>)((ForwardingMultimap<K, Property>)this.impl.unpack().map((Function<? super GameProfile, ? extends PropertyMap>)GameProfile::properties, (Function<? super net.minecraft.world.item.component.ResolvableProfile.Partial, ? extends PropertyMap>)net.minecraft.world.item.component.ResolvableProfile.Partial::properties)).values().stream().map(prop -> PlayerHeadObjectContents.property(prop.name(), prop.value(), prop.signature())).toList()).texture(this.impl.skinPatch().body().map((Function<? super ClientAsset.ResourceTexture, ?>)ClientAsset.ResourceTexture::id).map((Function<? super Object, ? extends Key>)PaperAdventure::asAdventure).orElse(null));
    }
    
    record PaperSkinPatch(Key body, Key cape, Key elytra, PlayerTextures.SkinModel model) implements SkinPatch {
        static PaperSkinPatch asPaper(final PlayerSkin.Patch patch) {
            if (patch == PlayerSkin.Patch.EMPTY) {
                return (PaperSkinPatch)SkinPatch.empty();
            }
            return new PaperSkinPatch(patch.body().map((Function<? super ClientAsset.ResourceTexture, ?>)ClientAsset.ResourceTexture::id).map((Function<? super Object, ? extends Key>)PaperAdventure::asAdventure).orElse(null), patch.cape().map((Function<? super ClientAsset.ResourceTexture, ?>)ClientAsset.ResourceTexture::id).map((Function<? super Object, ? extends Key>)PaperAdventure::asAdventure).orElse(null), patch.elytra().map((Function<? super ClientAsset.ResourceTexture, ?>)ClientAsset.ResourceTexture::id).map((Function<? super Object, ? extends Key>)PaperAdventure::asAdventure).orElse(null), patch.model().map(m -> (m == PlayerModelType.SLIM) ? PlayerTextures.SkinModel.SLIM : PlayerTextures.SkinModel.CLASSIC).orElse(null));
        }
        
        PlayerSkin.Patch asVanilla() {
            return PlayerSkin.Patch.create(Optional.ofNullable(this.body).map(key -> new ClientAsset.ResourceTexture(PaperAdventure.asVanilla(key))), Optional.ofNullable(this.cape).map(key -> new ClientAsset.ResourceTexture(PaperAdventure.asVanilla(key))), Optional.ofNullable(this.elytra).map(key -> new ClientAsset.ResourceTexture(PaperAdventure.asVanilla(key))), Optional.ofNullable(this.model).map(m -> (m == PlayerTextures.SkinModel.SLIM) ? PlayerModelType.SLIM : PlayerModelType.WIDE));
        }
    }
    
    static final class SkinPatchBuilderImpl implements SkinPatchBuilder
    {
        private Key body;
        private Key cape;
        private Key elytra;
        private PlayerTextures.SkinModel model;
        
        @Override
        public SkinPatchBuilder body(final Key body) {
            this.body = body;
            return this;
        }
        
        @Override
        public SkinPatchBuilder cape(final Key cape) {
            this.cape = cape;
            return this;
        }
        
        @Override
        public SkinPatchBuilder elytra(final Key elytra) {
            this.elytra = elytra;
            return this;
        }
        
        @Override
        public SkinPatchBuilder model(final PlayerTextures.SkinModel model) {
            this.model = model;
            return this;
        }
        
        @Override
        public SkinPatch build() {
            if (this.body == null && this.cape == null && this.elytra == null && this.model == null) {
                return SkinPatch.empty();
            }
            return new PaperSkinPatch(this.body, this.cape, this.elytra, this.model);
        }
    }
    
    static final class BuilderImpl implements Builder
    {
        private final PropertyMap propertyMap;
        private String name;
        private UUID uuid;
        private PaperSkinPatch skinPatch;
        
        BuilderImpl() {
            this.propertyMap = new MutablePropertyMap();
            this.skinPatch = (PaperSkinPatch)SkinPatch.empty();
        }
        
        @Override
        public Builder name(final String name) {
            if (name != null) {
                Preconditions.checkArgument(name.length() <= 16, "name cannot be more than 16 characters, was %s", name.length());
                Preconditions.checkArgument(StringUtil.isValidPlayerName(name), "name cannot include invalid characters, was %s", name);
            }
            this.name = name;
            return this;
        }
        
        @Override
        public Builder uuid(final UUID uuid) {
            this.uuid = uuid;
            return this;
        }
        
        @Override
        public Builder addProperty(final ProfileProperty property) {
            final Property newProperty = new Property(property.getName(), property.getValue(), property.getSignature());
            if (!this.propertyMap.containsEntry(property.getName(), newProperty)) {
                final int newSize = this.propertyMap.size() + 1;
                Preconditions.checkArgument(newSize <= 16, "Cannot have more than 16 properties, was %s", newSize);
            }
            this.propertyMap.put(property.getName(), newProperty);
            return this;
        }
        
        @Override
        public Builder addProperties(final Collection<ProfileProperty> properties) {
            properties.forEach(this::addProperty);
            return this;
        }
        
        @Override
        public Builder skinPatch(final SkinPatch patch) {
            Preconditions.checkArgument(patch != null, (Object)"patch cannot be null");
            this.skinPatch = (PaperSkinPatch)patch;
            return this;
        }
        
        @Override
        public Builder skinPatch(final Consumer<SkinPatchBuilder> configure) {
            Preconditions.checkArgument(configure != null, (Object)"configure cannot be null");
            final SkinPatchBuilder builder = SkinPatch.skinPatch();
            builder.body(this.skinPatch.body());
            builder.cape(this.skinPatch.cape());
            builder.elytra(this.skinPatch.elytra());
            builder.model(this.skinPatch.model());
            configure.accept(builder);
            this.skinPatch = ((DataComponentBuilder<PaperSkinPatch>)builder).build();
            return this;
        }
        
        @Override
        public ResolvableProfile build() {
            if (this.propertyMap.isEmpty() && this.uuid == null != (this.name == null)) {
                return new PaperResolvableProfile(new net.minecraft.world.item.component.ResolvableProfile.Dynamic((this.name != null) ? Either.left(this.name) : Either.right(this.uuid), this.skinPatch.asVanilla()));
            }
            return new PaperResolvableProfile(new net.minecraft.world.item.component.ResolvableProfile.Static(Either.right(new net.minecraft.world.item.component.ResolvableProfile.Partial(Optional.ofNullable(this.name), Optional.ofNullable(this.uuid), new PropertyMap(this.propertyMap))), this.skinPatch.asVanilla()));
        }
    }
}
