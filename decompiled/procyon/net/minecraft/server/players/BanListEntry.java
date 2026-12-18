// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.players;

import java.util.Locale;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import java.text.ParseException;
import com.google.gson.JsonObject;
import java.util.Date;
import java.text.SimpleDateFormat;

public abstract class BanListEntry<T> extends StoredUserEntry<T>
{
    public static final SimpleDateFormat DATE_FORMAT;
    public static final String EXPIRES_NEVER = "forever";
    protected final Date created;
    protected final String source;
    protected final Date expires;
    protected final String reason;
    
    public BanListEntry(final T user, final Date created, final String source, final Date expires, final String reason) {
        super(user);
        this.created = ((created == null) ? new Date() : created);
        this.source = ((source == null) ? "(Unknown)" : source);
        this.expires = expires;
        this.reason = reason;
    }
    
    protected BanListEntry(final T user, final JsonObject entryData) {
        super(checkExpiry(user, entryData));
        Date date;
        try {
            date = (entryData.has("created") ? BanListEntry.DATE_FORMAT.parse(entryData.get("created").getAsString()) : new Date());
        }
        catch (final ParseException var7) {
            date = new Date();
        }
        this.created = date;
        this.source = (entryData.has("source") ? entryData.get("source").getAsString() : "(Unknown)");
        Date date2;
        try {
            date2 = (entryData.has("expires") ? BanListEntry.DATE_FORMAT.parse(entryData.get("expires").getAsString()) : null);
        }
        catch (final ParseException var8) {
            date2 = null;
        }
        this.expires = date2;
        this.reason = (entryData.has("reason") ? entryData.get("reason").getAsString() : null);
    }
    
    public Date getCreated() {
        return this.created;
    }
    
    public String getSource() {
        return this.source;
    }
    
    public Date getExpires() {
        return this.expires;
    }
    
    public String getReason() {
        return this.reason;
    }
    
    public Component getReasonMessage() {
        final String reason = this.getReason();
        return (reason == null) ? Component.translatable("multiplayer.disconnect.banned.reason.default") : Component.literal(reason);
    }
    
    public abstract Component getDisplayName();
    
    @Override
    boolean hasExpired() {
        return this.expires != null && this.expires.before(new Date());
    }
    
    @Override
    protected void serialize(final JsonObject data) {
        data.addProperty("created", BanListEntry.DATE_FORMAT.format(this.created));
        data.addProperty("source", this.source);
        data.addProperty("expires", (this.expires == null) ? "forever" : BanListEntry.DATE_FORMAT.format(this.expires));
        data.addProperty("reason", this.reason);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            final BanListEntry<?> banListEntry = (BanListEntry<?>)other;
            return Objects.equals(this.source, banListEntry.source) && Objects.equals(this.expires, banListEntry.expires) && Objects.equals(this.reason, banListEntry.reason) && Objects.equals(this.getUser(), banListEntry.getUser());
        }
        return false;
    }
    
    private static <T> T checkExpiry(final T object, final JsonObject jsonobject) {
        Date expires = null;
        try {
            expires = (jsonobject.has("expires") ? BanListEntry.DATE_FORMAT.parse(jsonobject.get("expires").getAsString()) : null);
        }
        catch (final ParseException ex) {}
        if (expires == null || expires.after(new Date())) {
            return object;
        }
        return null;
    }
    
    static {
        DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.ROOT);
    }
}
