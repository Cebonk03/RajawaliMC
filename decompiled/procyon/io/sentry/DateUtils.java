// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Locale;
import java.text.DateFormat;
import java.math.RoundingMode;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import org.jetbrains.annotations.NotNull;
import java.util.TimeZone;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class DateUtils
{
    private static final String UTC = "UTC";
    private static final String ISO_FORMAT = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    private static final String ISO_FORMAT_WITH_MILLIS = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    @NotNull
    private static final TimeZone UTC_TIMEZONE;
    @NotNull
    private static final ThreadLocal<SimpleDateFormat> SDF_ISO_FORMAT_WITH_MILLIS_UTC;
    @NotNull
    private static final ThreadLocal<SimpleDateFormat> SDF_ISO_FORMAT_UTC;
    
    private DateUtils() {
    }
    
    @NotNull
    public static Date getCurrentDateTime() {
        final Calendar calendar = Calendar.getInstance(DateUtils.UTC_TIMEZONE);
        return calendar.getTime();
    }
    
    @NotNull
    public static Date getDateTime(@NotNull final String timestamp) throws IllegalArgumentException {
        try {
            return DateUtils.SDF_ISO_FORMAT_WITH_MILLIS_UTC.get().parse(timestamp);
        }
        catch (final ParseException e) {
            try {
                return DateUtils.SDF_ISO_FORMAT_UTC.get().parse(timestamp);
            }
            catch (final ParseException ex) {
                throw new IllegalArgumentException("timestamp is not ISO format " + timestamp);
            }
        }
    }
    
    @NotNull
    public static Date getDateTimeWithMillisPrecision(@NotNull final String timestamp) throws IllegalArgumentException {
        try {
            return getDateTime(new BigDecimal(timestamp).setScale(3, RoundingMode.DOWN).movePointRight(3).longValue());
        }
        catch (final NumberFormatException e) {
            throw new IllegalArgumentException("timestamp is not millis format " + timestamp);
        }
    }
    
    @NotNull
    public static String getTimestamp(@NotNull final Date date) {
        final DateFormat df = DateUtils.SDF_ISO_FORMAT_WITH_MILLIS_UTC.get();
        return df.format(date);
    }
    
    @NotNull
    public static Date getDateTime(final long millis) {
        final Calendar calendar = Calendar.getInstance(DateUtils.UTC_TIMEZONE);
        calendar.setTimeInMillis(millis);
        return calendar.getTime();
    }
    
    static {
        UTC_TIMEZONE = TimeZone.getTimeZone("UTC");
        SDF_ISO_FORMAT_WITH_MILLIS_UTC = new ThreadLocal<SimpleDateFormat>() {
            @Override
            protected SimpleDateFormat initialValue() {
                final SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT);
                simpleDateFormat.setTimeZone(DateUtils.UTC_TIMEZONE);
                return simpleDateFormat;
            }
        };
        SDF_ISO_FORMAT_UTC = new ThreadLocal<SimpleDateFormat>() {
            @Override
            protected SimpleDateFormat initialValue() {
                final SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
                simpleDateFormat.setTimeZone(DateUtils.UTC_TIMEZONE);
                return simpleDateFormat;
            }
        };
    }
}
