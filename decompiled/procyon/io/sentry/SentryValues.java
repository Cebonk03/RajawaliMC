// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.NotNull;
import java.util.Collection;
import java.util.ArrayList;
import org.jetbrains.annotations.Nullable;
import java.util.List;

final class SentryValues<T>
{
    private final List<T> values;
    
    SentryValues(@Nullable List<T> values) {
        if (values == null) {
            values = new ArrayList<T>(0);
        }
        this.values = new ArrayList<T>((Collection<? extends T>)values);
    }
    
    @NotNull
    public List<T> getValues() {
        return this.values;
    }
}
