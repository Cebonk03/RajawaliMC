// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import java.util.concurrent.Executor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Util;
import java.util.function.Function;
import net.minecraft.core.UUIDUtil;
import com.mojang.authlib.properties.PropertyMap;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.players.ProfileResolver;
import java.util.UUID;
import com.mojang.datafixers.util.Either;
import net.minecraft.world.entity.player.PlayerSkin;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public abstract sealed class ResolvableProfile implements TooltipProvider permits Static, Dynamic
{
    private static final Codec<ResolvableProfile> FULL_CODEC;
    public static final Codec<ResolvableProfile> CODEC;
    public static final StreamCodec<ByteBuf, ResolvableProfile> STREAM_CODEC;
    protected final GameProfile partialProfile;
    protected final PlayerSkin.Patch skinPatch;
    
    private static ResolvableProfile create(final Either<GameProfile, Partial> contents, final PlayerSkin.Patch skinPatch) {
        return contents.map(gameProfile -> new Static(Either.left(gameProfile), skinPatch), partial -> {
            ResolvableProfile resolvableProfile = null;
            if (partial.properties.isEmpty() && partial.id.isPresent() != partial.name.isPresent()) {
                resolvableProfile = partial.name.map(string -> new Dynamic(Either.left(string), skinPatch)).orElseGet(() -> new Dynamic(Either.right(partial.id.get()), skinPatch));
            }
            else {
                new(net.minecraft.world.item.component.ResolvableProfile.Static.class)();
                new Static(Either.right(partial), skinPatch);
            }
            return resolvableProfile;
        });
    }
    
    public static ResolvableProfile createResolved(final GameProfile profile) {
        return new Static(Either.left(profile), PlayerSkin.Patch.EMPTY);
    }
    
    public static ResolvableProfile createUnresolved(final String name) {
        return new Dynamic(Either.left(name), PlayerSkin.Patch.EMPTY);
    }
    
    public static ResolvableProfile createUnresolved(final UUID id) {
        return new Dynamic(Either.right(id), PlayerSkin.Patch.EMPTY);
    }
    
    public abstract Either<GameProfile, Partial> unpack();
    
    protected ResolvableProfile(final GameProfile partialProfile, final PlayerSkin.Patch skinPatch) {
        this.partialProfile = partialProfile;
        this.skinPatch = skinPatch;
    }
    
    public abstract CompletableFuture<GameProfile> resolveProfile(final ProfileResolver p0);
    
    public GameProfile partialProfile() {
        return this.partialProfile;
    }
    
    public PlayerSkin.Patch skinPatch() {
        return this.skinPatch;
    }
    
    static GameProfile createPartialProfile(final Optional<String> name, final Optional<UUID> id, final PropertyMap properties) {
        final String string = name.orElse("");
        final UUID uuid = id.orElseGet(() -> name.map(UUIDUtil::createOfflinePlayerUUID).orElse(Util.NIL_UUID));
        return new GameProfile(uuid, string, properties);
    }
    
    public abstract Optional<String> name();
    
    static {
        FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.mapEither(ExtraCodecs.STORED_GAME_PROFILE, Partial.MAP_CODEC).forGetter(ResolvableProfile::unpack), PlayerSkin.Patch.MAP_CODEC.forGetter(ResolvableProfile::skinPatch)).apply(instance, ResolvableProfile::create));
        CODEC = Codec.withAlternative(ResolvableProfile.FULL_CODEC, ExtraCodecs.PLAYER_NAME, ResolvableProfile::createUnresolved);
        STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.either(ByteBufCodecs.GAME_PROFILE, Partial.STREAM_CODEC), ResolvableProfile::unpack, (StreamCodec<? super ByteBuf, PlayerSkin.Patch>)PlayerSkin.Patch.STREAM_CODEC, ResolvableProfile::skinPatch, ResolvableProfile::create);
    }
    
    public static final class Dynamic extends ResolvableProfile
    {
        private static final Component DYNAMIC_TOOLTIP;
        private final Either<String, UUID> nameOrId;
        
        public Dynamic(final Either<String, UUID> nameOrId, final PlayerSkin.Patch skinPatch) {
            super(ResolvableProfile.createPartialProfile(nameOrId.left(), nameOrId.right(), PropertyMap.EMPTY), skinPatch);
            this.nameOrId = nameOrId;
        }
        
        @Override
        public Optional<String> name() {
            return this.nameOrId.left();
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this != other) {
                if (other instanceof final Dynamic dynamic) {
                    if (this.nameOrId.equals(dynamic.nameOrId) && super.skinPatch.equals(dynamic.skinPatch)) {
                        return true;
                    }
                }
                return false;
            }
            return true;
        }
        
        @Override
        public int hashCode() {
            final int i = 31 + this.nameOrId.hashCode();
            return 31 * i + super.skinPatch.hashCode();
        }
        
        @Override
        public Either<GameProfile, Partial> unpack() {
            return Either.right(new Partial(this.nameOrId.left(), this.nameOrId.right(), PropertyMap.EMPTY));
        }
        
        @Override
        public CompletableFuture<GameProfile> resolveProfile(final ProfileResolver resolver) {
            return CompletableFuture.supplyAsync(() -> resolver.fetchByNameOrId(this.nameOrId).orElse(super.partialProfile), Util.nonCriticalIoPool());
        }
        
        @Override
        public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
            tooltipAdder.accept(Dynamic.DYNAMIC_TOOLTIP);
        }
        
        static {
            DYNAMIC_TOOLTIP = Component.translatable("component.profile.dynamic").withStyle(ChatFormatting.GRAY);
        }
    }
    
    record Partial(Optional<String> name, Optional<UUID> id, PropertyMap properties) {
        public static final Partial EMPTY;
        public static final MapCodec<Partial> MAP_CODEC;
        public static final StreamCodec<ByteBuf, Partial> STREAM_CODEC;
        
        private GameProfile createProfile() {
            return ResolvableProfile.createPartialProfile(this.name, this.id, this.properties);
        }
        
        static {
            EMPTY = new Partial(Optional.empty(), Optional.empty(), PropertyMap.EMPTY);
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.PLAYER_NAME.optionalFieldOf("name").forGetter(Partial::name), UUIDUtil.CODEC.optionalFieldOf("id").forGetter(Partial::id), UUIDUtil.STRING_CODEC.lenientOptionalFieldOf("Id").forGetter($ -> Optional.empty()), ExtraCodecs.PROPERTY_MAP.optionalFieldOf("properties", PropertyMap.EMPTY).forGetter(Partial::properties)).apply(instance, (name, uuid, uuid2, propertyMap) -> new Partial(name, uuid2.or(() -> uuid), propertyMap)));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Optional>)ByteBufCodecs.PLAYER_NAME.apply(ByteBufCodecs::optional), Partial::name, (StreamCodec<? super ByteBuf, Optional>)UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs::optional), Partial::id, (StreamCodec<? super ByteBuf, PropertyMap>)ByteBufCodecs.GAME_PROFILE_PROPERTIES, Partial::properties, Partial::new);
        }
    }
    
    public static final class Static extends ResolvableProfile
    {
        public static final Static EMPTY;
        private final Either<GameProfile, Partial> contents;
        
        public Static(final Either<GameProfile, Partial> contents, final PlayerSkin.Patch skinPatch) {
            super(contents.map(gameProfile -> gameProfile, (Function<? super Partial, ? extends GameProfile>)Partial::createProfile), skinPatch);
            this.contents = contents;
        }
        
        @Override
        public CompletableFuture<GameProfile> resolveProfile(final ProfileResolver resolver) {
            return CompletableFuture.completedFuture(super.partialProfile);
        }
        
        @Override
        public Either<GameProfile, Partial> unpack() {
            return this.contents;
        }
        
        @Override
        public Optional<String> name() {
            return this.contents.map(gameProfile -> Optional.of(gameProfile.name()), partial -> partial.name);
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this != other) {
                if (other instanceof final Static _static) {
                    if (this.contents.equals(_static.contents) && super.skinPatch.equals(_static.skinPatch)) {
                        return true;
                    }
                }
                return false;
            }
            return true;
        }
        
        @Override
        public int hashCode() {
            final int i = 31 + this.contents.hashCode();
            return 31 * i + super.skinPatch.hashCode();
        }
        
        @Override
        public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        }
        
        static {
            EMPTY = new Static(Either.right(Partial.EMPTY), PlayerSkin.Patch.EMPTY);
        }
    }
}
