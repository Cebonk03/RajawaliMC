/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.command;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.audience.ForwardingAudience;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public interface ProxiedCommandSender
extends CommandSender,
ForwardingAudience.Single {
    @NotNull
    public CommandSender getCaller();

    @NotNull
    public CommandSender getCallee();

    @Override
    default public void sendMessage(@NotNull Identity source, @NotNull Component message, @NotNull MessageType type) {
        ForwardingAudience.Single.super.sendMessage(source, message, type);
    }

    @Override
    @NotNull
    default public Audience audience() {
        return this.getCaller();
    }
}

