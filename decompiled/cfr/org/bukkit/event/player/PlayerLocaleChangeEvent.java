/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import java.util.Locale;
import java.util.Objects;
import net.kyori.adventure.translation.Translator;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class PlayerLocaleChangeEvent
extends PlayerEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final String locale;
    private final Locale adventure$locale;
    private static transient /* synthetic */ String WQNFCIsHpu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerLocaleChangeEvent(@NotNull Player player, @NotNull String locale) {
        super(player);
        this.locale = locale;
        this.adventure$locale = Objects.requireNonNullElse(Translator.parseLocale(locale), Locale.US);
    }

    @Deprecated
    @NotNull
    public String getLocale() {
        return this.locale;
    }

    @NotNull
    public Locale locale() {
        return this.adventure$locale;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

