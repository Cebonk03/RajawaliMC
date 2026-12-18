/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.Breadcrumb;
import io.sentry.protocol.User;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IScopeObserver {
    public void setUser(@Nullable User var1);

    public void addBreadcrumb(@NotNull Breadcrumb var1);

    public void setTag(@NotNull String var1, @NotNull String var2);

    public void removeTag(@NotNull String var1);

    public void setExtra(@NotNull String var1, @NotNull String var2);

    public void removeExtra(@NotNull String var1);
}

