/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import java.net.URI;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Experimental
public interface ServerLinks {
    @Nullable
    public ServerLink getLink(@NotNull Type var1);

    @NotNull
    public List<ServerLink> getLinks();

    @NotNull
    public ServerLink setLink(@NotNull Type var1, @NotNull URI var2);

    @NotNull
    public ServerLink addLink(@NotNull Type var1, @NotNull URI var2);

    @NotNull
    public ServerLink addLink(@NotNull Component var1, @NotNull URI var2);

    @Deprecated
    @NotNull
    public ServerLink addLink(@NotNull String var1, @NotNull URI var2);

    public boolean removeLink(@NotNull ServerLink var1);

    @NotNull
    public ServerLinks copy();

    public static enum Type {
        REPORT_BUG,
        COMMUNITY_GUIDELINES,
        SUPPORT,
        STATUS,
        FEEDBACK,
        COMMUNITY,
        WEBSITE,
        FORUMS,
        NEWS,
        ANNOUNCEMENTS;

    }

    public static interface ServerLink {
        @Nullable
        public Type getType();

        @NotNull
        public Component displayName();

        @Deprecated
        @NotNull
        public String getDisplayName();

        @NotNull
        public URI getUrl();
    }
}

