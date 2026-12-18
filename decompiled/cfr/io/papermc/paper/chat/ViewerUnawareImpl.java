/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.chat;

import io.papermc.paper.chat.ChatRenderer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Internal
sealed class ViewerUnawareImpl
implements ChatRenderer,
ChatRenderer.ViewerUnaware {
    private final ChatRenderer.ViewerUnaware unaware;
    private @Nullable Component message;
    private static transient /* synthetic */ String aSolnUkbEi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    ViewerUnawareImpl(ChatRenderer.ViewerUnaware unaware) {
        this.unaware = unaware;
    }

    @Override
    public Component render(Player source, Component sourceDisplayName, Component message, Audience viewer) {
        return this.render(source, sourceDisplayName, message);
    }

    @Override
    public Component render(Player source, Component sourceDisplayName, Component message) {
        if (this.message == null) {
            this.message = this.unaware.render(source, sourceDisplayName, message);
        }
        return this.message;
    }

    static final class Default
    extends ViewerUnawareImpl
    implements ChatRenderer.Default {
        private static transient /* synthetic */ String FWRkzDqmuQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        Default(ChatRenderer.ViewerUnaware unaware) {
            super(unaware);
        }
    }
}

