/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.players;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.datafixers.util.Either;
import io.papermc.paper.profile.PaperFilledProfileCache;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.players.UserNameToIdResolver;
import net.minecraft.util.StringUtil;

public interface ProfileResolver {
    public Optional<GameProfile> fetchByName(String var1);

    public Optional<GameProfile> fetchById(UUID var1);

    default public Optional<GameProfile> fetchByNameOrId(Either<String, UUID> nameOrId) {
        return nameOrId.map(this::fetchByName, this::fetchById);
    }

    public static class Cached
    implements ProfileResolver {
        private final LoadingCache<String, Optional<GameProfile>> profileCacheByName;
        final LoadingCache<UUID, Optional<GameProfile>> profileCacheById;
        private static transient /* synthetic */ String CgRKFdUepe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Cached(final MinecraftSessionService sessionService, final UserNameToIdResolver resolver, final PaperFilledProfileCache paperCache) {
            this.profileCacheById = CacheBuilder.newBuilder().expireAfterAccess(Duration.ofMinutes(10L)).maximumSize(256L).build(new CacheLoader<UUID, Optional<GameProfile>>(this){
                private static transient /* synthetic */ String AwFhaVpsNy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                @Override
                public Optional<GameProfile> load(UUID id) {
                    ProfileResult profileResult = sessionService.fetchProfile(id, true);
                    return Optional.ofNullable(profileResult).map(ProfileResult::profile).map(profile -> {
                        paperCache.add((GameProfile)profile);
                        return profile;
                    });
                }
            });
            this.profileCacheByName = CacheBuilder.newBuilder().expireAfterAccess(Duration.ofMinutes(10L)).maximumSize(256L).build(new CacheLoader<String, Optional<GameProfile>>(){
                private static transient /* synthetic */ String iEdouSQOmd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                @Override
                public Optional<GameProfile> load(String name) {
                    return resolver.get(name).flatMap(nameAndId -> profileCacheById.getUnchecked(nameAndId.id()));
                }
            });
        }

        @Override
        public Optional<GameProfile> fetchByName(String name) {
            return StringUtil.isValidPlayerName(name) ? this.profileCacheByName.getUnchecked(name) : Optional.empty();
        }

        @Override
        public Optional<GameProfile> fetchById(UUID id) {
            return this.profileCacheById.getUnchecked(id);
        }
    }
}

