// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import net.minecraft.util.StringUtil;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.google.common.cache.CacheLoader;
import java.time.Duration;
import com.google.common.cache.CacheBuilder;
import io.papermc.paper.profile.PaperFilledProfileCache;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.google.common.cache.LoadingCache;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import java.util.Optional;

public interface ProfileResolver
{
    Optional<GameProfile> fetchByName(final String p0);
    
    Optional<GameProfile> fetchById(final UUID p0);
    
    default Optional<GameProfile> fetchByNameOrId(final Either<String, UUID> nameOrId) {
        return nameOrId.map((Function<? super String, ? extends Optional<GameProfile>>)this::fetchByName, (Function<? super UUID, ? extends Optional<GameProfile>>)this::fetchById);
    }
    
    public static class Cached implements ProfileResolver
    {
        private final LoadingCache<String, Optional<GameProfile>> profileCacheByName;
        final LoadingCache<UUID, Optional<GameProfile>> profileCacheById;
        
        public Cached(final MinecraftSessionService sessionService, final UserNameToIdResolver resolver, final PaperFilledProfileCache paperCache) {
            this.profileCacheById = CacheBuilder.newBuilder().expireAfterAccess(Duration.ofMinutes(10L)).maximumSize(256L).build((CacheLoader<? super UUID, Optional<GameProfile>>)new CacheLoader<UUID, Optional<GameProfile>>(this) {
                @Override
                public Optional<GameProfile> load(final UUID id) {
                    final ProfileResult profileResult = sessionService.fetchProfile(id, true);
                    return Optional.ofNullable(profileResult).map((Function<? super ProfileResult, ?>)ProfileResult::profile).map(profile -> {
                        final Object val$paperCache = paperCache;
                        paperCache.add(profile);
                        return profile;
                    });
                }
            });
            this.profileCacheByName = CacheBuilder.newBuilder().expireAfterAccess(Duration.ofMinutes(10L)).maximumSize(256L).build((CacheLoader<? super String, Optional<GameProfile>>)new CacheLoader<String, Optional<GameProfile>>() {
                @Override
                public Optional<GameProfile> load(final String name) {
                    return resolver.get(name).flatMap(nameAndId -> Cached.this.profileCacheById.getUnchecked(nameAndId.id()));
                }
            });
        }
        
        @Override
        public Optional<GameProfile> fetchByName(final String name) {
            return StringUtil.isValidPlayerName(name) ? this.profileCacheByName.getUnchecked(name) : Optional.empty();
        }
        
        @Override
        public Optional<GameProfile> fetchById(final UUID id) {
            return this.profileCacheById.getUnchecked(id);
        }
    }
}
