// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.yggdrasil;

import org.slf4j.LoggerFactory;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.EnvironmentParser;
import java.net.URL;
import com.mojang.authlib.minecraft.client.MinecraftClient;
import javax.annotation.Nullable;
import java.net.Proxy;
import com.mojang.authlib.Environment;
import org.slf4j.Logger;
import com.mojang.authlib.HttpAuthenticationService;

public class YggdrasilAuthenticationService extends HttpAuthenticationService
{
    private static final Logger LOGGER;
    private final Environment environment;
    private final ServicesKeySet servicesKeySet;
    
    public YggdrasilAuthenticationService(final Proxy proxy) {
        this(proxy, null, determineEnvironment());
    }
    
    public YggdrasilAuthenticationService(final Proxy proxy, final Environment environment) {
        this(proxy, null, environment);
    }
    
    private YggdrasilAuthenticationService(final Proxy proxy, @Nullable final ServicesKeySet servicesKeySet, final Environment environment) {
        super(proxy);
        this.environment = environment;
        YggdrasilAuthenticationService.LOGGER.info("Environment: {}", environment);
        final MinecraftClient client = MinecraftClient.unauthenticated(proxy);
        final URL publicKeySetUrl = HttpAuthenticationService.constantURL(environment.servicesHost() + "/publickeys");
        this.servicesKeySet = ((servicesKeySet != null) ? servicesKeySet : YggdrasilServicesKeyInfo.get(publicKeySetUrl, client));
    }
    
    public static YggdrasilAuthenticationService createOffline(final Proxy proxy) {
        return new YggdrasilAuthenticationService(proxy, ServicesKeySet.EMPTY, determineEnvironment());
    }
    
    public static YggdrasilAuthenticationService createOffline(final Proxy proxy, final Environment environment) {
        return new YggdrasilAuthenticationService(proxy, ServicesKeySet.EMPTY, environment);
    }
    
    private static Environment determineEnvironment() {
        return EnvironmentParser.getEnvironmentFromProperties().orElse(YggdrasilEnvironment.PROD.getEnvironment());
    }
    
    @Override
    public MinecraftSessionService createMinecraftSessionService() {
        return new YggdrasilMinecraftSessionService(this.servicesKeySet, this.getProxy(), this.environment);
    }
    
    @Override
    public GameProfileRepository createProfileRepository() {
        return new YggdrasilGameProfileRepository(this.getProxy(), this.environment);
    }
    
    public UserApiService createUserApiService(final String accessToken) {
        return (UserApiService)new YggdrasilUserApiService(accessToken, this.getProxy(), this.environment);
    }
    
    public ServicesKeySet getServicesKeySet() {
        return this.servicesKeySet;
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(YggdrasilAuthenticationService.class);
    }
}
