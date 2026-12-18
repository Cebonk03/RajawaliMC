// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.util.internal.instant;

import java.util.Objects;
import org.apache.logging.log4j.core.time.Instant;
import java.time.temporal.ChronoUnit;

public interface InstantFormatter
{
    ChronoUnit getPrecision();
    
    default String format(final Instant instant) {
        Objects.requireNonNull(instant, "instant");
        final StringBuilder buffer = new StringBuilder();
        this.formatTo(buffer, instant);
        return buffer.toString();
    }
    
    void formatTo(final StringBuilder buffer, final Instant instant);
}
