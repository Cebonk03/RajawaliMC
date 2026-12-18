package io.sentry.transport;

import io.sentry.ILogger;
import io.sentry.SentryEnvelope;
import io.sentry.SentryEnvelopeItem;
import io.sentry.SentryLevel;
import io.sentry.hints.Retryable;
import io.sentry.hints.SubmissionResult;
import io.sentry.util.StringUtils;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RateLimiter {
   private static final int HTTP_RETRY_AFTER_DEFAULT_DELAY_MILLIS = 60000;
   @NotNull
   private final ICurrentDateProvider currentDateProvider;
   @NotNull
   private final ILogger logger;
   @NotNull
   private final Map<RateLimiter.DataCategory, Date> sentryRetryAfterLimit = new ConcurrentHashMap<>();

   public RateLimiter(@NotNull ICurrentDateProvider currentDateProvider, @NotNull ILogger logger) {
      this.currentDateProvider = currentDateProvider;
      this.logger = logger;
   }

   public RateLimiter(@NotNull ILogger logger) {
      this(CurrentDateProvider.getInstance(), logger);
   }

   @Nullable
   public SentryEnvelope filter(@NotNull SentryEnvelope envelope, @Nullable Object hint) {
      List<SentryEnvelopeItem> dropItems = null;

      for (SentryEnvelopeItem item : envelope.getItems()) {
         if (this.isRetryAfter(item.getHeader().getType().getItemType())) {
            if (dropItems == null) {
               dropItems = new ArrayList<>();
            }

            dropItems.add(item);
         }
      }

      if (dropItems != null) {
         this.logger.log(SentryLevel.INFO, "%d items will be dropped due rate limiting.", dropItems.size());
         List<SentryEnvelopeItem> toSend = new ArrayList<>();

         for (SentryEnvelopeItem item : envelope.getItems()) {
            if (!dropItems.contains(item)) {
               toSend.add(item);
            }
         }

         if (toSend.isEmpty()) {
            this.logger.log(SentryLevel.INFO, "Envelope discarded due all items rate limited.");
            markHintWhenSendingFailed(hint, false);
            return null;
         } else {
            return new SentryEnvelope(envelope.getHeader(), toSend);
         }
      } else {
         return envelope;
      }
   }

   private static void markHintWhenSendingFailed(@Nullable Object hint, boolean retry) {
      if (hint instanceof SubmissionResult) {
         ((SubmissionResult)hint).setResult(false);
      }

      if (hint instanceof Retryable) {
         ((Retryable)hint).setRetry(retry);
      }
   }

   private boolean isRetryAfter(@NotNull String itemType) {
      RateLimiter.DataCategory dataCategory = this.getCategoryFromItemType(itemType);
      Date currentDate = new Date(this.currentDateProvider.getCurrentTimeMillis());
      Date dateAllCategories = this.sentryRetryAfterLimit.get(RateLimiter.DataCategory.All);
      if (dateAllCategories != null && !currentDate.after(dateAllCategories)) {
         return true;
      }

      if (RateLimiter.DataCategory.Unknown.equals(dataCategory)) {
         return false;
      }

      Date dateCategory = this.sentryRetryAfterLimit.get(dataCategory);
      return dateCategory != null ? !currentDate.after(dateCategory) : false;
   }

   @NotNull
   private RateLimiter.DataCategory getCategoryFromItemType(@NotNull String itemType) {
      switch (itemType) {
         case "event":
            return RateLimiter.DataCategory.Error;
         case "session":
            return RateLimiter.DataCategory.Session;
         case "attachment":
            return RateLimiter.DataCategory.Attachment;
         case "transaction":
            return RateLimiter.DataCategory.Transaction;
         default:
            return RateLimiter.DataCategory.Unknown;
      }
   }

   public void updateRetryAfterLimits(@Nullable String sentryRateLimitHeader, @Nullable String retryAfterHeader, int errorCode) {
      if (sentryRateLimitHeader != null) {
         for (String limit : sentryRateLimitHeader.split(",", -1)) {
            limit = limit.replace(" ", "");
            String[] retryAfterAndCategories = limit.split(":", -1);
            if (retryAfterAndCategories.length > 0) {
               String retryAfter = retryAfterAndCategories[0];
               long retryAfterMillis = this.parseRetryAfterOrDefault(retryAfter);
               if (retryAfterAndCategories.length > 1) {
                  String allCategories = retryAfterAndCategories[1];
                  Date date = new Date(this.currentDateProvider.getCurrentTimeMillis() + retryAfterMillis);
                  if (allCategories != null && !allCategories.isEmpty()) {
                     String[] categories = allCategories.split(";", -1);

                     for (String catItem : categories) {
                        RateLimiter.DataCategory dataCategory = RateLimiter.DataCategory.Unknown;

                        try {
                           String catItemCapitalized = StringUtils.capitalize(catItem);
                           if (catItemCapitalized != null) {
                              dataCategory = RateLimiter.DataCategory.valueOf(catItemCapitalized);
                           } else {
                              this.logger.log(SentryLevel.ERROR, "Couldn't capitalize: %s", catItem);
                           }
                        } catch (IllegalArgumentException e) {
                           this.logger.log(SentryLevel.INFO, e, "Unknown category: %s", catItem);
                        }

                        if (!RateLimiter.DataCategory.Unknown.equals(dataCategory)) {
                           this.applyRetryAfterOnlyIfLonger(dataCategory, date);
                        }
                     }
                  } else {
                     this.applyRetryAfterOnlyIfLonger(RateLimiter.DataCategory.All, date);
                  }
               }
            }
         }
      } else if (errorCode == 429) {
         long retryAfterMillis = this.parseRetryAfterOrDefault(retryAfterHeader);
         Date date = new Date(this.currentDateProvider.getCurrentTimeMillis() + retryAfterMillis);
         this.applyRetryAfterOnlyIfLonger(RateLimiter.DataCategory.All, date);
      }
   }

   private void applyRetryAfterOnlyIfLonger(@NotNull RateLimiter.DataCategory dataCategory, @NotNull Date date) {
      Date oldDate = this.sentryRetryAfterLimit.get(dataCategory);
      if (oldDate == null || date.after(oldDate)) {
         this.sentryRetryAfterLimit.put(dataCategory, date);
      }
   }

   private long parseRetryAfterOrDefault(@Nullable String retryAfterHeader) {
      long retryAfterMillis = 60000L;
      if (retryAfterHeader != null) {
         try {
            retryAfterMillis = (long)(Double.parseDouble(retryAfterHeader) * 1000.0);
         } catch (NumberFormatException var5) {
         }
      }

      return retryAfterMillis;
   }

   private enum DataCategory {
      All("__all__"),
      Default("default"),
      Error("error"),
      Session("session"),
      Attachment("attachment"),
      Transaction("transaction"),
      Security("security"),
      Unknown("unknown");

      private final String category;

      DataCategory(@NotNull String category) {
         this.category = category;
      }

      public String getCategory() {
         return this.category;
      }
   }
}
