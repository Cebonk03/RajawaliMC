/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.chat;

import io.papermc.paper.chat.ViewerUnawareImpl;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@FunctionalInterface
public interface ChatRenderer {
    @ApiStatus.OverrideOnly
    public Component render(Player var1, Component var2, Component var3, Audience var4);

    public static ChatRenderer defaultRenderer() {
        return new ViewerUnawareImpl.Default((source, sourceDisplayName, message) -> Component.translatable("chat.type.text", sourceDisplayName, message));
    }

    public static ChatRenderer viewerUnaware(ViewerUnaware renderer) {
        return new ViewerUnawareImpl(renderer);
    }

    public static interface ViewerUnaware {
        @ApiStatus.OverrideOnly
        public Component render(Player var1, Component var2, Component var3);
    }

    @ApiStatus.Internal
    public static sealed interface Default
    extends ChatRenderer,
    ViewerUnaware
    permits ViewerUnawareImpl.Default {
    }
}

