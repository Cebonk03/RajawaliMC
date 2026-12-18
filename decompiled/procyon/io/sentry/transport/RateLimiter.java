// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.transport;

import io.sentry.util.StringUtils;
import io.sentry.hints.Retryable;
import io.sentry.hints.SubmissionResult;
import java.util.Iterator;
import java.util.List;
import io.sentry.SentryLevel;
import java.util.ArrayList;
import io.sentry.SentryEnvelopeItem;
import org.jetbrains.annotations.Nullable;
import io.sentry.SentryEnvelope;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Date;
import java.util.Map;
import io.sentry.ILogger;
import org.jetbrains.annotations.NotNull;

public final class RateLimiter
{
    private static final int HTTP_RETRY_AFTER_DEFAULT_DELAY_MILLIS = 60000;
    @NotNull
    private final ICurrentDateProvider currentDateProvider;
    @NotNull
    private final ILogger logger;
    @NotNull
    private final Map<DataCategory, Date> sentryRetryAfterLimit;
    
    public RateLimiter(@NotNull final ICurrentDateProvider currentDateProvider, @NotNull final ILogger logger) {
        this.sentryRetryAfterLimit = new ConcurrentHashMap<DataCategory, Date>();
        this.currentDateProvider = currentDateProvider;
        this.logger = logger;
    }
    
    public RateLimiter(@NotNull final ILogger logger) {
        this(CurrentDateProvider.getInstance(), logger);
    }
    
    @Nullable
    public SentryEnvelope filter(@NotNull final SentryEnvelope envelope, @Nullable final Object hint) {
        List<SentryEnvelopeItem> dropItems = null;
        for (final SentryEnvelopeItem item : envelope.getItems()) {
            if (this.isRetryAfter(item.getHeader().getType().getItemType())) {
                if (dropItems == null) {
                    dropItems = new ArrayList<SentryEnvelopeItem>();
                }
                dropItems.add(item);
            }
        }
        if (dropItems == null) {
            return envelope;
        }
        this.logger.log(SentryLevel.INFO, "%d items will be dropped due rate limiting.", dropItems.size());
        final List<SentryEnvelopeItem> toSend = new ArrayList<SentryEnvelopeItem>();
        for (final SentryEnvelopeItem item2 : envelope.getItems()) {
            if (!dropItems.contains(item2)) {
                toSend.add(item2);
            }
        }
        if (toSend.isEmpty()) {
            this.logger.log(SentryLevel.INFO, "Envelope discarded due all items rate limited.", new Object[0]);
            markHintWhenSendingFailed(hint, false);
            return null;
        }
        return new SentryEnvelope(envelope.getHeader(), toSend);
    }
    
    private static void markHintWhenSendingFailed(@Nullable final Object hint, final boolean retry) {
        if (hint instanceof SubmissionResult) {
            ((SubmissionResult)hint).setResult(false);
        }
        if (hint instanceof Retryable) {
            ((Retryable)hint).setRetry(retry);
        }
    }
    
    private boolean isRetryAfter(@NotNull final String itemType) {
        final DataCategory dataCategory = this.getCategoryFromItemType(itemType);
        final Date currentDate = new Date(this.currentDateProvider.getCurrentTimeMillis());
        final Date dateAllCategories = this.sentryRetryAfterLimit.get(DataCategory.All);
        if (dateAllCategories != null && !currentDate.after(dateAllCategories)) {
            return true;
        }
        if (DataCategory.Unknown.equals(dataCategory)) {
            return false;
        }
        final Date dateCategory = this.sentryRetryAfterLimit.get(dataCategory);
        return dateCategory != null && !currentDate.after(dateCategory);
    }
    
    @NotNull
    private DataCategory getCategoryFromItemType(@NotNull final String itemType) {
        switch (itemType) {
            case "event": {
                return DataCategory.Error;
            }
            case "session": {
                return DataCategory.Session;
            }
            case "attachment": {
                return DataCategory.Attachment;
            }
            case "transaction": {
                return DataCategory.Transaction;
            }
            default: {
                return DataCategory.Unknown;
            }
        }
    }
    
    public void updateRetryAfterLimits(@Nullable final String sentryRateLimitHeader, @Nullable final String retryAfterHeader, final int errorCode) {
        if (sentryRateLimitHeader != null) {
            for (String limit : sentryRateLimitHeader.split(",", -1)) {
                limit = limit.replace(" ", "");
                final String[] retryAfterAndCategories = limit.split(":", -1);
                if (retryAfterAndCategories.length > 0) {
                    final String retryAfter = retryAfterAndCategories[0];
                    final long retryAfterMillis = this.parseRetryAfterOrDefault(retryAfter);
                    if (retryAfterAndCategories.length > 1) {
                        final String allCategories = retryAfterAndCategories[1];
                        final Date date = new Date(this.currentDateProvider.getCurrentTimeMillis() + retryAfterMillis);
                        if (allCategories != null && !allCategories.isEmpty()) {
                            final String[] split2;
                            final String[] categories = split2 = allCategories.split(";", -1);
                            for (final String catItem : split2) {
                                DataCategory dataCategory = DataCategory.Unknown;
                                try {
                                    final String catItemCapitalized = StringUtils.capitalize(catItem);
                                    if (catItemCapitalized != null) {
                                        dataCategory = DataCategory.valueOf(catItemCapitalized);
                                    }
                                    else {
                                        this.logger.log(SentryLevel.ERROR, "Couldn't capitalize: %s", catItem);
                                    }
                                }
                                catch (final IllegalArgumentException e) {
                                    this.logger.log(SentryLevel.INFO, e, "Unknown category: %s", catItem);
                                }
                                if (!DataCategory.Unknown.equals(dataCategory)) {
                                    this.applyRetryAfterOnlyIfLonger(dataCategory, date);
                                }
                            }
                        }
                        else {
                            this.applyRetryAfterOnlyIfLonger(DataCategory.All, date);
                        }
                    }
                }
            }
        }
        else if (errorCode == 429) {
            final long retryAfterMillis2 = this.parseRetryAfterOrDefault(retryAfterHeader);
            final Date date2 = new Date(this.currentDateProvider.getCurrentTimeMillis() + retryAfterMillis2);
            this.applyRetryAfterOnlyIfLonger(DataCategory.All, date2);
        }
    }
    
    private void applyRetryAfterOnlyIfLonger(@NotNull final DataCategory dataCategory, @NotNull final Date date) {
        final Date oldDate = this.sentryRetryAfterLimit.get(dataCategory);
        if (oldDate == null || date.after(oldDate)) {
            this.sentryRetryAfterLimit.put(dataCategory, date);
        }
    }
    
    private long parseRetryAfterOrDefault(@Nullable final String retryAfterHeader) {
        long retryAfterMillis = 60000L;
        if (retryAfterHeader != null) {
            try {
                retryAfterMillis = (long)(Double.parseDouble(retryAfterHeader) * 1000.0);
            }
            catch (final NumberFormatException ex) {}
        }
        return retryAfterMillis;
    }
    
    private enum DataCategory
    {
        All("__all__"), 
        Default("default"), 
        Error("error"), 
        Session("session"), 
        Attachment("attachment"), 
        Transaction("transaction"), 
        Security("security"), 
        Unknown("unknown");
        
        private final String category;
        
        private DataCategory(final String category) {
            this.category = category;
        }
        
        public String getCategory() {
            return this.category;
        }
    }
}
