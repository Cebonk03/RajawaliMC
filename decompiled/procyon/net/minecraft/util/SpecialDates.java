// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.time.Month;
import java.time.temporal.TemporalAccessor;
import java.time.ZonedDateTime;
import java.util.List;
import java.time.MonthDay;

public class SpecialDates
{
    public static final MonthDay HALLOWEEN;
    public static final List<MonthDay> CHRISTMAS_RANGE;
    public static final MonthDay CHRISTMAS;
    public static final MonthDay NEW_YEAR;
    
    public static MonthDay dayNow() {
        return MonthDay.from(ZonedDateTime.now());
    }
    
    public static boolean isHalloween() {
        return SpecialDates.HALLOWEEN.equals(dayNow());
    }
    
    public static boolean isExtendedChristmas() {
        return SpecialDates.CHRISTMAS_RANGE.contains(dayNow());
    }
    
    static {
        HALLOWEEN = MonthDay.of(Month.OCTOBER, 31);
        CHRISTMAS_RANGE = List.of(MonthDay.of(Month.DECEMBER, 24), MonthDay.of(Month.DECEMBER, 25), MonthDay.of(Month.DECEMBER, 26));
        CHRISTMAS = MonthDay.of(Month.DECEMBER, 24);
        NEW_YEAR = MonthDay.of(Month.JANUARY, 1);
    }
}
