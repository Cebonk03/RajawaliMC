// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.yggdrasil;

import java.util.function.Function;
import java.util.stream.Stream;
import java.util.Optional;
import javax.annotation.Nullable;
import com.mojang.authlib.Environment;

public enum YggdrasilEnvironment
{
    PROD("https://sessionserver.mojang.com", "https://api.minecraftservices.com", "https://api.mojang.com"), 
    STAGING("https://yggdrasil-auth-session-staging.mojang.zone", "https://api-staging.minecraftservices.com", "https://api-staging.mojang.com");
    
    private final Environment environment;
    
    private YggdrasilEnvironment(final String sessionHost, final String servicesHost, final String profilesHost) {
        this.environment = new Environment(sessionHost, servicesHost, profilesHost, this.name());
    }
    
    public Environment getEnvironment() {
        return this.environment;
    }
    
    public static Optional<Environment> fromString(@Nullable final String value) {
        return Stream.of(values()).filter(env -> value != null && value.equalsIgnoreCase(env.name())).findFirst().map((Function<? super YggdrasilEnvironment, ? extends Environment>)YggdrasilEnvironment::getEnvironment);
    }
}
