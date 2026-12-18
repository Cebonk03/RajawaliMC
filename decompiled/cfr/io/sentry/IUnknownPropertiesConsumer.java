/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Internal
public interface IUnknownPropertiesConsumer {
    public void acceptUnknownProperties(@NotNull Map<String, Object> var1);
}

