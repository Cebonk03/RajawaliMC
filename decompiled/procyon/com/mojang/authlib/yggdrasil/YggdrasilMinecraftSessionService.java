// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.yggdrasil;

import com.google.common.collect.ForwardingMultimap;
import org.slf4j.LoggerFactory;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import com.mojang.authlib.yggdrasil.response.MinecraftProfilePropertiesResponse;
import com.mojang.util.UndashedUuid;
import com.mojang.authlib.minecraft.InsecurePublicKeyException;
import java.util.Iterator;
import com.mojang.authlib.SignatureState;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.google.gson.JsonParseException;
import com.mojang.authlib.yggdrasil.response.MinecraftTexturesPayload;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.google.common.collect.Iterables;
import com.mojang.authlib.properties.Property;
import java.util.Map;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.yggdrasil.response.ProfileAction;
import java.util.Set;
import com.mojang.authlib.GameProfile;
import java.util.Objects;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.yggdrasil.response.HasJoinedMinecraftServerResponse;
import java.util.HashMap;
import javax.annotation.Nullable;
import java.net.InetAddress;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.MinecraftClientException;
import com.mojang.authlib.yggdrasil.request.JoinMinecraftServerRequest;
import com.mojang.authlib.HttpAuthenticationService;
import com.google.common.cache.CacheLoader;
import java.util.concurrent.TimeUnit;
import com.google.common.cache.CacheBuilder;
import java.lang.reflect.Type;
import com.mojang.util.UUIDTypeAdapter;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.Environment;
import java.net.Proxy;
import java.util.Optional;
import java.util.UUID;
import com.google.common.cache.LoadingCache;
import com.google.gson.Gson;
import java.net.URL;
import com.mojang.authlib.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import com.mojang.authlib.minecraft.MinecraftSessionService;

public class YggdrasilMinecraftSessionService implements MinecraftSessionService
{
    private static final Logger LOGGER;
    private final MinecraftClient client;
    private final ServicesKeySet servicesKeySet;
    private final String baseUrl;
    private final URL joinUrl;
    private final URL checkUrl;
    private final Gson gson;
    private final LoadingCache<UUID, Optional<ProfileResult>> insecureProfiles;
    
    protected YggdrasilMinecraftSessionService(final ServicesKeySet servicesKeySet, final Proxy proxy, final Environment env) {
        this.gson = new GsonBuilder().registerTypeAdapter(UUID.class, new UUIDTypeAdapter()).create();
        this.insecureProfiles = CacheBuilder.newBuilder().expireAfterWrite(6L, TimeUnit.HOURS).build((CacheLoader<? super UUID, Optional<ProfileResult>>)new CacheLoader<UUID, Optional<ProfileResult>>() {
            @Override
            public Optional<ProfileResult> load(final UUID key) {
                return Optional.ofNullable(YggdrasilMinecraftSessionService.this.fetchProfileUncached(key, false));
            }
        });
        this.client = MinecraftClient.unauthenticated(proxy);
        this.servicesKeySet = servicesKeySet;
        this.baseUrl = env.sessionHost() + "/session/minecraft/";
        this.joinUrl = HttpAuthenticationService.constantURL(this.baseUrl + "join");
        this.checkUrl = HttpAuthenticationService.constantURL(this.baseUrl + "hasJoined");
    }
    
    @Override
    public void joinServer(final UUID profileId, final String authenticationToken, final String serverId) throws AuthenticationException {
        final JoinMinecraftServerRequest request = new JoinMinecraftServerRequest(authenticationToken, profileId, serverId);
        try {
            this.client.post(this.joinUrl, request, Void.class);
        }
        catch (final MinecraftClientException e) {
            throw e.toAuthenticationException();
        }
    }
    
    @Nullable
    @Override
    public ProfileResult hasJoinedServer(final String profileName, final String serverId, @Nullable final InetAddress address) throws AuthenticationUnavailableException {
        final Map<String, Object> arguments = new HashMap<String, Object>();
        arguments.put("username", profileName);
        arguments.put("serverId", serverId);
        if (address != null) {
            arguments.put("ip", address.getHostAddress());
        }
        final URL url = HttpAuthenticationService.concatenateURL(this.checkUrl, HttpAuthenticationService.buildQuery(arguments));
        try {
            final HasJoinedMinecraftServerResponse response = this.client.get(url, HasJoinedMinecraftServerResponse.class);
            if (response != null && response.id() != null) {
                final GameProfile result = new GameProfile(response.id(), profileName, Objects.requireNonNullElse(response.properties(), PropertyMap.EMPTY));
                final Set<ProfileActionType> profileActions = extractProfileActionTypes(response.profileActions());
                return new ProfileResult(result, (Set)profileActions);
            }
            return null;
        }
        catch (final MinecraftClientException e) {
            final AuthenticationException authenticationException = e.toAuthenticationException();
            if (authenticationException instanceof final AuthenticationUnavailableException unavailable) {
                throw unavailable;
            }
            return null;
        }
    }
    
    @Nullable
    @Override
    public Property getPackedTextures(final GameProfile profile) {
        return Iterables.getFirst((Iterable<? extends Property>)((ForwardingMultimap<String, Object>)profile.properties()).get("textures"), (Property)null);
    }
    
    @Override
    public MinecraftProfileTextures unpackTextures(final Property packedTextures) {
        final String value = packedTextures.value();
        final SignatureState signatureState = this.getPropertySignatureState(packedTextures);
        MinecraftTexturesPayload result;
        try {
            final String json = new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
            result = this.gson.fromJson(json, MinecraftTexturesPayload.class);
        }
        catch (final JsonParseException | IllegalArgumentException e) {
            YggdrasilMinecraftSessionService.LOGGER.error("Could not decode textures payload", e);
            return MinecraftProfileTextures.EMPTY;
        }
        if (result == null || result.textures() == null || result.textures().isEmpty()) {
            return MinecraftProfileTextures.EMPTY;
        }
        final Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> textures = result.textures();
        for (final Map.Entry<MinecraftProfileTexture.Type, MinecraftProfileTexture> entry : textures.entrySet()) {
            final String url = entry.getValue().getUrl();
            if (url == null || !TextureUrlChecker.isAllowedTextureDomain(url)) {
                YggdrasilMinecraftSessionService.LOGGER.error("Textures payload url is invalid: {}", url);
                return MinecraftProfileTextures.EMPTY;
            }
        }
        return new MinecraftProfileTextures((MinecraftProfileTexture)textures.get(MinecraftProfileTexture.Type.SKIN), (MinecraftProfileTexture)textures.get(MinecraftProfileTexture.Type.CAPE), (MinecraftProfileTexture)textures.get(MinecraftProfileTexture.Type.ELYTRA), signatureState);
    }
    
    @Nullable
    @Override
    public ProfileResult fetchProfile(final UUID profileId, final boolean requireSecure) {
        if (!requireSecure) {
            return this.insecureProfiles.getUnchecked(profileId).orElse(null);
        }
        return this.fetchProfileUncached(profileId, true);
    }
    
    @Override
    public String getSecurePropertyValue(final Property property) throws InsecurePublicKeyException {
        switch (YggdrasilMinecraftSessionService.YggdrasilMinecraftSessionService$2.$SwitchMap$com$mojang$authlib$SignatureState[this.getPropertySignatureState(property).ordinal()]) {
            default: {
                throw new IncompatibleClassChangeError();
            }
            case 1: {
                throw new InsecurePublicKeyException.MissingException("Missing signature from \"" + property.name());
            }
            case 2: {
                throw new InsecurePublicKeyException.InvalidException("Property \"" + property.name() + "\" has been tampered with (signature invalid)");
            }
            case 3: {
                return property.value();
            }
        }
    }
    
    private SignatureState getPropertySignatureState(final Property property) {
        if (!property.hasSignature()) {
            return SignatureState.UNSIGNED;
        }
        if (this.servicesKeySet.keys(ServicesKeyType.PROFILE_PROPERTY).stream().noneMatch(key -> key.validateProperty(property))) {
            return SignatureState.INVALID;
        }
        return SignatureState.SIGNED;
    }
    
    @Nullable
    private ProfileResult fetchProfileUncached(final UUID profileId, final boolean requireSecure) {
        try {
            URL url = HttpAuthenticationService.constantURL(this.baseUrl + "profile/" + UndashedUuid.toString(profileId));
            url = HttpAuthenticationService.concatenateURL(url, "unsigned=" + !requireSecure);
            final MinecraftProfilePropertiesResponse response = this.client.get(url, MinecraftProfilePropertiesResponse.class);
            if (response == null) {
                YggdrasilMinecraftSessionService.LOGGER.debug("Couldn't fetch profile properties for {} as the profile does not exist", profileId);
                return null;
            }
            final GameProfile profile = response.profile();
            final Set<ProfileActionType> profileActions = extractProfileActionTypes(response.profileActions());
            YggdrasilMinecraftSessionService.LOGGER.debug("Successfully fetched profile properties for {}", profile);
            return new ProfileResult(profile, (Set)profileActions);
        }
        catch (final MinecraftClientException | IllegalArgumentException e) {
            YggdrasilMinecraftSessionService.LOGGER.warn("Couldn't look up profile properties for {}", profileId, e);
            return null;
        }
    }
    
    private static Set<ProfileActionType> extractProfileActionTypes(final Set<ProfileAction> response) {
        return response.stream().map((Function<? super Object, ?>)ProfileAction::type).collect((Collector<? super Object, ?, Set<ProfileActionType>>)Collectors.toSet());
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(YggdrasilMinecraftSessionService.class);
    }
}
