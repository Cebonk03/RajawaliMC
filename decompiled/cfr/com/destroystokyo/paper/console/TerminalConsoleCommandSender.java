/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.console;

import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.apache.logging.log4j.LogManager;
import org.bukkit.craftbukkit.command.CraftConsoleCommandSender;

public class TerminalConsoleCommandSender
extends CraftConsoleCommandSender {
    private static final ComponentLogger LOGGER = ComponentLogger.logger(LogManager.getRootLogger().getName());
    private static transient /* synthetic */ String jXAxUlRGbH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void sendRawMessage(String message) {
        TextComponent msg = LegacyComponentSerializer.legacySection().deserialize(message);
        this.sendMessage(Identity.nil(), (Component)msg, MessageType.SYSTEM);
    }

    @Override
    public void sendMessage(Identity identity, Component message, MessageType type) {
        LOGGER.info(message);
    }
}

