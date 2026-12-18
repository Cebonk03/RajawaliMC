// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.profile;

import com.destroystokyo.paper.event.profile.LookupProfileEvent;
import java.util.UUID;
import com.mojang.authlib.yggdrasil.response.NameAndId;
import java.util.Optional;
import java.util.Set;
import com.destroystokyo.paper.event.profile.PreLookupProfileEvent;
import com.google.common.collect.Sets;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.Environment;
import java.net.Proxy;
import com.mojang.authlib.yggdrasil.YggdrasilGameProfileRepository;

public class PaperGameProfileRepository extends YggdrasilGameProfileRepository
{
    public PaperGameProfileRepository(final Proxy proxy, final Environment environment) {
        super(proxy, environment);
    }
    
    @Override
    public void findProfilesByNames(final String[] names, final ProfileLookupCallback callback) {
        final Set<String> unfoundNames = (Set<String>)Sets.newHashSet();
        for (final String name : names) {
            final PreLookupProfileEvent event = new PreLookupProfileEvent(name);
            event.callEvent();
            if (event.getUUID() != null) {
                callback.onProfileLookupSucceeded(name, event.getUUID());
            }
            else {
                unfoundNames.add(name);
            }
        }
        if (!unfoundNames.isEmpty()) {
            final String[] namesArr = unfoundNames.toArray(new String[unfoundNames.size()]);
            super.findProfilesByNames(namesArr, new PreProfileLookupCallback(callback));
        }
    }
    
    @Override
    public Optional<NameAndId> findProfileByName(final String name) {
        final PreLookupProfileEvent event = new PreLookupProfileEvent(name);
        event.callEvent();
        if (event.getUUID() != null) {
            return Optional.of(new NameAndId(event.getUUID(), name));
        }
        return super.findProfileByName(name);
    }
    
    record PreProfileLookupCallback(ProfileLookupCallback callback) implements ProfileLookupCallback {
        @Override
        public void onProfileLookupSucceeded(final String profileName, final UUID profileId) {
            final PlayerProfile from = new CraftPlayerProfile(profileId, profileName);
            new LookupProfileEvent(from).callEvent();
            this.callback.onProfileLookupSucceeded(profileName, profileId);
        }
        
        @Override
        public void onProfileLookupFailed(final String profileName, final Exception exception) {
            this.callback.onProfileLookupFailed(profileName, exception);
        }
    }
}
