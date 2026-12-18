// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.yggdrasil;

import org.slf4j.LoggerFactory;
import java.util.Locale;
import com.mojang.authlib.exceptions.MinecraftClientHttpException;
import net.minecraft.server.MinecraftServer;
import java.util.Optional;
import java.util.Iterator;
import com.mojang.authlib.exceptions.MinecraftClientException;
import com.mojang.authlib.yggdrasil.response.NameAndId;
import java.util.HashSet;
import com.mojang.authlib.yggdrasil.response.ProfileSearchResultsResponse;
import java.util.function.Function;
import java.util.List;
import com.google.common.collect.Iterables;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import com.google.common.base.Strings;
import java.util.Arrays;
import java.util.Set;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.HttpAuthenticationService;
import com.mojang.authlib.Environment;
import java.net.Proxy;
import java.net.URL;
import com.mojang.authlib.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import com.mojang.authlib.GameProfileRepository;

public class YggdrasilGameProfileRepository implements GameProfileRepository
{
    private static final Logger LOGGER;
    private static final int ENTRIES_PER_PAGE = 2;
    private static final int MAX_FAIL_COUNT = 3;
    private static final int DELAY_BETWEEN_PAGES = 100;
    private static final int DELAY_BETWEEN_FAILURES = 750;
    private final MinecraftClient client;
    private final URL searchPageUrl;
    private final String nameLookupUrl;
    
    public YggdrasilGameProfileRepository(final Proxy proxy, final Environment environment) {
        this.client = MinecraftClient.unauthenticated(proxy);
        this.searchPageUrl = HttpAuthenticationService.constantURL(environment.profilesHost() + "/minecraft/profile/lookup/bulk/byname");
        this.nameLookupUrl = environment.profilesHost() + "/minecraft/profile/lookup/name/";
    }
    
    @Override
    public void findProfilesByNames(final String[] names, final ProfileLookupCallback callback) {
        String name = null;
        final Set<String> criteria = Arrays.stream(names).filter(name -> !Strings.isNullOrEmpty(name)).collect((Collector<? super String, ?, Set<String>>)Collectors.toSet());
        final int page = 0;
        boolean hasRequested = false;
        for (final List<String> request : Iterables.partition(criteria, 2)) {
            final List<String> normalizedRequest = request.stream().map((Function<? super Object, ? extends String>)YggdrasilGameProfileRepository::normalizeName).toList();
            int failCount = 0;
            boolean failed;
            do {
                failed = false;
                try {
                    final ProfileSearchResultsResponse response = this.client.post(this.searchPageUrl, normalizedRequest, ProfileSearchResultsResponse.class);
                    final List<NameAndId> results = (response != null) ? response.profiles() : List.of();
                    failCount = 0;
                    YggdrasilGameProfileRepository.LOGGER.debug("Page {} returned {} results, parsing", (Object)0, results.size());
                    final Set<String> received = new HashSet<String>(results.size());
                    for (final NameAndId profile : results) {
                        YggdrasilGameProfileRepository.LOGGER.debug("Successfully looked up profile {}", profile);
                        received.add(normalizeName(profile.name()));
                        callback.onProfileLookupSucceeded(profile.name(), profile.id());
                    }
                    final Iterator<String> iterator3 = request.iterator();
                    while (iterator3.hasNext()) {
                        name = iterator3.next();
                        if (received.contains(normalizeName(name))) {
                            continue;
                        }
                        YggdrasilGameProfileRepository.LOGGER.debug("Couldn't find profile {}", name);
                        callback.onProfileLookupFailed(name, new ProfileNotFoundException("Server did not find the requested profile"));
                    }
                    if (!hasRequested) {
                        hasRequested = true;
                    }
                    else {
                        try {
                            Thread.sleep(100L);
                        }
                        catch (final InterruptedException ex) {}
                    }
                }
                catch (final MinecraftClientException e) {
                    if (++failCount == 3) {
                        for (final String name2 : request) {
                            YggdrasilGameProfileRepository.LOGGER.debug("Couldn't find profile {} because of a server error", name2);
                            callback.onProfileLookupFailed(name2, e.toAuthenticationException());
                        }
                    }
                    else {
                        try {
                            Thread.sleep(750L);
                        }
                        catch (final InterruptedException ex2) {}
                        failed = true;
                    }
                }
            } while (failed);
        }
    }
    
    @Override
    public Optional<NameAndId> findProfileByName(final String name) {
        try {
            return Optional.ofNullable((NameAndId)this.client.get(HttpAuthenticationService.constantURL(this.nameLookupUrl + normalizeName(name)), (Class<T>)NameAndId.class));
        }
        catch (final MinecraftClientException e) {
            if (MinecraftServer.getServer().isDebugging() && e instanceof MinecraftClientHttpException) {
                final MinecraftClientHttpException httpException = (MinecraftClientHttpException)e;
                YggdrasilGameProfileRepository.LOGGER.warn("Couldn't find profile with name: {}. Received status {} - {}", name, httpException.getStatus(), httpException.getMessage(), e);
            }
            else if (MinecraftServer.getServer().isDebugging()) {
                YggdrasilGameProfileRepository.LOGGER.warn("Couldn't find profile with name: {}", name, e);
            }
            else {
                YggdrasilGameProfileRepository.LOGGER.warn("Couldn't find profile with name: {}", name);
            }
            return Optional.empty();
        }
    }
    
    private static String normalizeName(final String name) {
        return name.toLowerCase(Locale.ROOT);
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(YggdrasilGameProfileRepository.class);
    }
}
