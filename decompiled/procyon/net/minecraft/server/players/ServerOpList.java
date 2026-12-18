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

public class ServerOpList extends StoredUserList<NameAndId, ServerOpListEntry>
{
    public ServerOpList(final File file, final NotificationService notificationService) {
        super(file, notificationService);
    }
    
    @Override
    protected StoredUserEntry<NameAndId> createEntry(final JsonObject entryData) {
        return new ServerOpListEntry(entryData);
    }
    
    @Override
    public String[] getUserList() {
        return ((StoredUserList<K, ServerOpListEntry>)this).getEntries().stream().map((Function<? super ServerOpListEntry, ?>)StoredUserEntry::getUser).filter(Objects::nonNull).map((Function<? super Object, ?>)NameAndId::name).toArray(String[]::new);
    }
    
    @Override
    public boolean add(final ServerOpListEntry entry) {
        if (super.add(entry)) {
            if (entry.getUser() != null) {
                super.notificationService.playerOped(entry);
            }
            return true;
        }
        return false;
    }
    
    @Override
    public boolean remove(final NameAndId user) {
        final ServerOpListEntry serverOpListEntry = this.get(user);
        if (super.remove(user)) {
            if (serverOpListEntry != null) {
                super.notificationService.playerDeoped(serverOpListEntry);
            }
            return true;
        }
        return false;
    }
    
    @Override
    public void clear() {
        for (final ServerOpListEntry serverOpListEntry : ((StoredUserList<K, ServerOpListEntry>)this).getEntries()) {
            if (serverOpListEntry.getUser() != null) {
                super.notificationService.playerDeoped(serverOpListEntry);
            }
        }
        super.clear();
    }
    
    public boolean canBypassPlayerLimit(final NameAndId nameAndId) {
        final ServerOpListEntry serverOpListEntry = this.get(nameAndId);
        return serverOpListEntry != null && serverOpListEntry.getBypassesPlayerLimit();
    }
    
    @Override
    protected String getKeyForUser(final NameAndId user) {
        return user.id().toString();
    }
}
