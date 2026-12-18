// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import com.mojang.authlib.yggdrasil.ServicesKeyType;
import net.minecraft.util.SignatureValidator;
import java.nio.file.Path;
import io.papermc.paper.profile.PaperFilledProfileCache;
import io.papermc.paper.configuration.PaperConfigurations;
import net.minecraft.server.players.CachedUserNameToIdResolver;
import joptsimple.OptionSet;
import java.io.File;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.server.players.UserNameToIdResolver;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.yggdrasil.ServicesKeySet;
import com.mojang.authlib.minecraft.MinecraftSessionService;

record Services(MinecraftSessionService sessionService, ServicesKeySet servicesKeySet, GameProfileRepository profileRepository, UserNameToIdResolver nameToIdCache, ProfileResolver profileResolver, @Nullable PaperServices paper) {
    public static final String USERID_CACHE_FILE = "usercache.json";
    
    public Services(final MinecraftSessionService sessionService, final ServicesKeySet servicesKeySet, final GameProfileRepository profileRepository, final UserNameToIdResolver nameToIdCache, final ProfileResolver profileResolver) {
        this(sessionService, servicesKeySet, profileRepository, nameToIdCache, profileResolver, null);
    }
    
    public PaperServices paper() {
        return Objects.requireNonNull(this.paper);
    }
    
    public static Services create(final YggdrasilAuthenticationService authenticationService, final File profileRepository, final File userCacheFile, final OptionSet optionSet) throws Exception {
        final MinecraftSessionService minecraftSessionService = authenticationService.createMinecraftSessionService();
        final GameProfileRepository gameProfileRepository = authenticationService.createProfileRepository();
        final UserNameToIdResolver userNameToIdResolver = new CachedUserNameToIdResolver(gameProfileRepository, userCacheFile);
        final Path legacyConfigPath = ((File)optionSet.valueOf("paper-settings")).toPath();
        final Path configDirPath = ((File)optionSet.valueOf("paper-settings-directory")).toPath();
        final PaperConfigurations paperConfigurations = PaperConfigurations.setup(legacyConfigPath, configDirPath, profileRepository.toPath(), (File)optionSet.valueOf("spigot-settings"));
        final PaperServices paperServices = new PaperServices(paperConfigurations, new PaperFilledProfileCache());
        final ProfileResolver profileResolver = new ProfileResolver.Cached(minecraftSessionService, userNameToIdResolver, paperServices.filledProfileCache());
        return new Services(minecraftSessionService, authenticationService.getServicesKeySet(), gameProfileRepository, userNameToIdResolver, profileResolver, paperServices);
    }
    
    public SignatureValidator profileKeySignatureValidator() {
        return SignatureValidator.from(this.servicesKeySet, ServicesKeyType.PROFILE_KEY);
    }
    
    public boolean canValidateProfileKeys() {
        return !this.servicesKeySet.keys(ServicesKeyType.PROFILE_KEY).isEmpty();
    }
    
    record PaperServices(PaperConfigurations configurations, PaperFilledProfileCache filledProfileCache) {}
}
