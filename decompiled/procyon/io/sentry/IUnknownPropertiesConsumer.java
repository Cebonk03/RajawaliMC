// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.NotNull;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface IUnknownPropertiesConsumer
{
    void acceptUnknownProperties(@NotNull final Map<String, Object> p0);
}
