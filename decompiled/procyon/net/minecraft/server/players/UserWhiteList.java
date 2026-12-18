// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.Function;
import java.util.Iterator;
import io.papermc.paper.event.server.WhitelistStateUpdateEvent;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import com.google.gson.JsonObject;
import net.minecraft.server.notifications.NotificationService;
import java.io.File;

public class UserWhiteList extends StoredUserList<NameAndId, UserWhiteListEntry>
{
    public UserWhiteList(final File file, final NotificationService notificationService) {
        super(file, notificationService);
    }
    
    @Override
    protected StoredUserEntry<NameAndId> createEntry(final JsonObject entryData) {
        return new UserWhiteListEntry(entryData);
    }
    
    public boolean isWhiteListed(final NameAndId nameAndId) {
        return ((StoredUserList<NameAndId, V>)this).contains(nameAndId);
    }
    
    @Override
    public boolean add(final UserWhiteListEntry entry) {
        if (!new WhitelistStateUpdateEvent(CraftPlayerProfile.asBukkitCopy(entry.getUser().toUncompletedGameProfile()), WhitelistStateUpdateEvent.WhitelistStatus.ADDED).callEvent()) {
            return false;
        }
        if (super.add(entry)) {
            if (entry.getUser() != null) {
                super.notificationService.playerAddedToAllowlist(entry.getUser());
            }
            return true;
        }
        return false;
    }
    
    @Override
    public boolean remove(final NameAndId user) {
        if (!new WhitelistStateUpdateEvent(CraftPlayerProfile.asBukkitCopy(user.toUncompletedGameProfile()), WhitelistStateUpdateEvent.WhitelistStatus.REMOVED).callEvent()) {
            return false;
        }
        if (super.remove(user)) {
            super.notificationService.playerRemovedFromAllowlist(user);
            return true;
        }
        return false;
    }
    
    @Override
    public void clear() {
        for (final UserWhiteListEntry userWhiteListEntry : ((StoredUserList<K, UserWhiteListEntry>)this).getEntries()) {
            if (userWhiteListEntry.getUser() != null) {
                super.notificationService.playerRemovedFromAllowlist(userWhiteListEntry.getUser());
            }
        }
        super.clear();
    }
    
    @Override
    public String[] getUserList() {
        return ((StoredUserList<K, UserWhiteListEntry>)this).getEntries().stream().map((Function<? super UserWhiteListEntry, ?>)StoredUserEntry::getUser).filter(Objects::nonNull).map((Function<? super Object, ?>)NameAndId::name).toArray(String[]::new);
    }
    
    @Override
    protected String getKeyForUser(final NameAndId user) {
        return user.id().toString();
    }
}
