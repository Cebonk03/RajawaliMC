// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib;

import org.slf4j.LoggerFactory;
import java.util.List;
import com.mojang.authlib.yggdrasil.YggdrasilEnvironment;
import java.util.Optional;
import org.slf4j.Logger;
import javax.annotation.Nullable;

public class EnvironmentParser
{
    @Nullable
    private static String environmentOverride;
    private static final String PROP_PREFIX = "minecraft.api.";
    private static final Logger LOGGER;
    public static final String PROP_ENV = "minecraft.api.env";
    public static final String PROP_SESSION_HOST = "minecraft.api.session.host";
    public static final String PROP_SERVICES_HOST = "minecraft.api.services.host";
    public static final String PROP_PROFILES_HOST = "minecraft.api.profiles.host";
    
    public static void setEnvironmentOverride(@Nullable final String override) {
        EnvironmentParser.environmentOverride = override;
    }
    
    public static Optional<Environment> getEnvironmentFromProperties() {
        final String envName = (EnvironmentParser.environmentOverride != null) ? EnvironmentParser.environmentOverride : System.getProperty("minecraft.api.env");
        final Optional<Environment> env = YggdrasilEnvironment.fromString(envName);
        return env.isPresent() ? env : fromHostNames();
    }
    
    private static Optional<Environment> fromHostNames() {
        final String session = System.getProperty("minecraft.api.session.host");
        final String services = System.getProperty("minecraft.api.services.host");
        final String profiles = System.getProperty("minecraft.api.profiles.host");
        if (services != null && session != null && profiles != null) {
            return Optional.of(new Environment(session, services, profiles, "properties"));
        }
        if (services != null || session != null || profiles != null) {
            EnvironmentParser.LOGGER.info("Ignoring hosts properties. All need to be set: {}", List.of("minecraft.api.services.host", "minecraft.api.session.host", "minecraft.api.profiles.host"));
        }
        return Optional.empty();
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(EnvironmentParser.class);
    }
}
