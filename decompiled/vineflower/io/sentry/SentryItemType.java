package io.sentry;

import io.sentry.protocol.SentryTransaction;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public enum SentryItemType {
   Session("session"),
   Event("event"),
   UserFeedback("user_report"),
   Attachment("attachment"),
   Transaction("transaction"),
   Unknown("__unknown__");

   private final String itemType;

   public static SentryItemType resolve(Object item) {
      if (item instanceof SentryEvent) {
         return Event;
      } else if (item instanceof SentryTransaction) {
         return Transaction;
      } else {
         return item instanceof Session ? Session : Attachment;
      }
   }

   SentryItemType(String itemType) {
      this.itemType = itemType;
   }

   public String getItemType() {
      return this.itemType;
   }
}
