// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.profile;

import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import com.destroystokyo.paper.event.profile.FillProfileEvent;
import java.util.Set;
import java.util.Collections;
import com.destroystokyo.paper.event.profile.PreFillProfileEvent;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.Environment;
import java.net.Proxy;
import com.mojang.authlib.yggdrasil.ServicesKeySet;
import com.mojang.authlib.yggdrasil.YggdrasilMinecraftSessionService;

public class PaperMinecraftSessionService extends YggdrasilMinecraftSessionService
{
    protected PaperMinecraftSessionService(final ServicesKeySet servicesKeySet, final Proxy proxy, final Environment environment) {
        super(servicesKeySet, proxy, environment);
    }
    
    @Nullable
    public ProfileResult fetchProfile(GameProfile profile, final boolean requireSecure) {
        final CraftPlayerProfile playerProfile = (CraftPlayerProfile)CraftPlayerProfile.asBukkitCopy(profile);
        new PreFillProfileEvent(playerProfile).callEvent();
        profile = playerProfile.getGameProfile();
        if (profile.properties().containsKey("textures")) {
            return new ProfileResult(profile, (Set)Collections.emptySet());
        }
        ProfileResult result = super.fetchProfile(profile.id(), requireSecure);
        if (result != null) {
            final FillProfileEvent event = new FillProfileEvent(CraftPlayerProfile.asBukkitCopy(result.profile()));
            event.callEvent();
            result = new ProfileResult(CraftPlayerProfile.asAuthlibCopy(event.getPlayerProfile()), result.actions());
        }
        return result;
    }
    
    @Deprecated
    @Nullable
    @Override
    public ProfileResult fetchProfile(final UUID profileId, final boolean requireSecure) {
        return super.fetchProfile(profileId, requireSecure);
    }
}
