/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.commands;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import org.bukkit.command.CommandSender;

public class DelegatingCommandSource
implements CommandSource {
    private final CommandSource delegate;
    private static transient /* synthetic */ String ylfbioMpPP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DelegatingCommandSource(CommandSource delegate) {
        this.delegate = delegate;
    }

    @Override
    public void sendSystemMessage(Component message) {
        this.delegate.sendSystemMessage(message);
    }

    @Override
    public boolean acceptsSuccess() {
        return this.delegate.acceptsSuccess();
    }

    @Override
    public boolean acceptsFailure() {
        return this.delegate.acceptsFailure();
    }

    @Override
    public boolean shouldInformAdmins() {
        return this.delegate.shouldInformAdmins();
    }

    @Override
    public CommandSender getBukkitSender(CommandSourceStack wrapper) {
        return this.delegate.getBukkitSender(wrapper);
    }
}

