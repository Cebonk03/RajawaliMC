// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import org.jetbrains.annotations.TestOnly;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class MeasurementValue
{
    private final float value;
    
    public MeasurementValue(final float value) {
        this.value = value;
    }
    
    @TestOnly
    public float getValue() {
        return this.value;
    }
}
