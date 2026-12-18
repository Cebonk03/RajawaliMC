// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import io.sentry.protocol.User;

public interface IScopeObserver
{
    void setUser(@Nullable final User p0);
    
    void addBreadcrumb(@NotNull final Breadcrumb p0);
    
    void setTag(@NotNull final String p0, @NotNull final String p1);
    
    void removeTag(@NotNull final String p0);
    
    void setExtra(@NotNull final String p0, @NotNull final String p1);
    
    void removeExtra(@NotNull final String p0);
}
