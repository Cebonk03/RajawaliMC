// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.stats;

import java.util.Objects;
import java.text.NumberFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.text.DecimalFormat;

public interface StatFormatter
{
    public static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("########0.00", DecimalFormatSymbols.getInstance(Locale.ROOT));
    public static final StatFormatter DEFAULT = integerInstance::format;
    public static final StatFormatter DIVIDE_BY_TEN = decimal -> StatFormatter.DECIMAL_FORMAT.format(decimal * 0.1);
    public static final StatFormatter DISTANCE = distance -> {
        final double d = distance / 100.0;
        final double d2 = d / 1000.0;
        if (d2 > 0.5) {
            return StatFormatter.DECIMAL_FORMAT.format(d2) + " km";
        }
        else {
            return (d > 0.5) ? (StatFormatter.DECIMAL_FORMAT.format(d) + " m") : (distance + " cm");
        }
    };
    public static final StatFormatter TIME = time -> {
        final double d3 = time / 20.0;
        final double d4 = d3 / 60.0;
        final double d5 = d4 / 60.0;
        final double d6 = d5 / 24.0;
        final double d7 = d6 / 365.0;
        if (d7 > 0.5) {
            return StatFormatter.DECIMAL_FORMAT.format(d7) + " y";
        }
        else if (d6 > 0.5) {
            return StatFormatter.DECIMAL_FORMAT.format(d6) + " d";
        }
        else if (d5 > 0.5) {
            return StatFormatter.DECIMAL_FORMAT.format(d5) + " h";
        }
        else {
            return (d4 > 0.5) ? (StatFormatter.DECIMAL_FORMAT.format(d4) + " min") : (d3 + " s");
        }
    };
    
    String format(final int p0);
    
    default static {
        final NumberFormat integerInstance = NumberFormat.getIntegerInstance(Locale.US);
        Objects.requireNonNull(integerInstance);
    }
}
