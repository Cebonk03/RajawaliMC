// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.protocol.SentryTransaction;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public enum SentryItemType
{
    Session("session"), 
    Event("event"), 
    UserFeedback("user_report"), 
    Attachment("attachment"), 
    Transaction("transaction"), 
    Unknown("__unknown__");
    
    private final String itemType;
    
    public static SentryItemType resolve(final Object item) {
        if (item instanceof SentryEvent) {
            return SentryItemType.Event;
        }
        if (item instanceof SentryTransaction) {
            return SentryItemType.Transaction;
        }
        if (item instanceof Session) {
            return SentryItemType.Session;
        }
        return SentryItemType.Attachment;
    }
    
    private SentryItemType(final String itemType) {
        this.itemType = itemType;
    }
    
    public String getItemType() {
        return this.itemType;
    }
}
