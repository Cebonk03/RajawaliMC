// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import java.util.Iterator;
import java.net.SocketAddress;
import com.google.gson.JsonObject;
import net.minecraft.server.notifications.NotificationService;
import java.io.File;

public class IpBanList extends StoredUserList<String, IpBanListEntry>
{
    public IpBanList(final File file, final NotificationService notificationService) {
        super(file, notificationService);
    }
    
    @Override
    protected StoredUserEntry<String> createEntry(final JsonObject entryData) {
        return new IpBanListEntry(entryData);
    }
    
    public boolean isBanned(final SocketAddress address) {
        final String ipFromAddress = this.getIpFromAddress(address);
        return ((StoredUserList<String, V>)this).contains(ipFromAddress);
    }
    
    public boolean isBanned(final String address) {
        return ((StoredUserList<String, V>)this).contains(address);
    }
    
    public IpBanListEntry get(final SocketAddress address) {
        final String ipFromAddress = this.getIpFromAddress(address);
        return this.get(ipFromAddress);
    }
    
    private String getIpFromAddress(final SocketAddress address) {
        String string = address.toString();
        if (string.contains("/")) {
            string = string.substring(string.indexOf(47) + 1);
        }
        if (string.contains(":")) {
            string = string.substring(0, string.indexOf(58));
        }
        return string;
    }
    
    @Override
    public boolean add(final IpBanListEntry entry) {
        if (super.add(entry)) {
            if (entry.getUser() != null) {
                super.notificationService.ipBanned(entry);
            }
            return true;
        }
        return false;
    }
    
    @Override
    public boolean remove(final String user) {
        if (super.remove(user)) {
            super.notificationService.ipUnbanned(user);
            return true;
        }
        return false;
    }
    
    @Override
    public void clear() {
        for (final IpBanListEntry ipBanListEntry : ((StoredUserList<K, IpBanListEntry>)this).getEntries()) {
            if (ipBanListEntry.getUser() != null) {
                super.notificationService.ipUnbanned(ipBanListEntry.getUser());
            }
        }
        super.clear();
    }
}
