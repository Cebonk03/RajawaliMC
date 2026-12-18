// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import java.util.Iterator;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.Function;
import com.google.gson.JsonObject;
import net.minecraft.server.notifications.NotificationService;
import java.io.File;

public class UserBanList extends StoredUserList<NameAndId, UserBanListEntry>
{
    public UserBanList(final File file, final NotificationService notificationService) {
        super(file, notificationService);
    }
    
    @Override
    protected StoredUserEntry<NameAndId> createEntry(final JsonObject entryData) {
        return new UserBanListEntry(entryData);
    }
    
    public boolean isBanned(final NameAndId nameAndId) {
        return ((StoredUserList<NameAndId, V>)this).contains(nameAndId);
    }
    
    @Override
    public String[] getUserList() {
        return ((StoredUserList<K, UserBanListEntry>)this).getEntries().stream().map((Function<? super UserBanListEntry, ?>)StoredUserEntry::getUser).filter(Objects::nonNull).map((Function<? super Object, ?>)NameAndId::name).toArray(String[]::new);
    }
    
    @Override
    protected String getKeyForUser(final NameAndId user) {
        return user.id().toString();
    }
    
    @Override
    public boolean add(final UserBanListEntry entry) {
        if (super.add(entry)) {
            if (entry.getUser() != null) {
                super.notificationService.playerBanned(entry);
            }
            return true;
        }
        return false;
    }
    
    @Override
    public boolean remove(final NameAndId user) {
        if (super.remove(user)) {
            super.notificationService.playerUnbanned(user);
            return true;
        }
        return false;
    }
    
    @Override
    public void clear() {
        for (final UserBanListEntry userBanListEntry : ((StoredUserList<K, UserBanListEntry>)this).getEntries()) {
            if (userBanListEntry.getUser() != null) {
                super.notificationService.playerUnbanned(userBanListEntry.getUser());
            }
        }
        super.clear();
    }
}
