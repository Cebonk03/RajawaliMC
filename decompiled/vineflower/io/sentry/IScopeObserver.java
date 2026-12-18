package io.sentry;

import io.sentry.protocol.User;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IScopeObserver {
   void setUser(@Nullable User var1);

   void addBreadcrumb(@NotNull Breadcrumb var1);

   void setTag(@NotNull String var1, @NotNull String var2);

   void removeTag(@NotNull String var1);

   void setExtra(@NotNull String var1, @NotNull String var2);

   void removeExtra(@NotNull String var1);
}
