// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.console;

import org.apache.logging.log4j.LogManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.craftbukkit.command.CraftConsoleCommandSender;

public class TerminalConsoleCommandSender extends CraftConsoleCommandSender
{
    private static final ComponentLogger LOGGER;
    
    @Override
    public void sendRawMessage(final String message) {
        final Component msg = LegacyComponentSerializer.legacySection().deserialize(message);
        this.sendMessage(Identity.nil(), msg, MessageType.SYSTEM);
    }
    
    @Override
    public void sendMessage(final Identity identity, final Component message, final MessageType type) {
        TerminalConsoleCommandSender.LOGGER.info(message);
    }
    
    static {
        LOGGER = ComponentLogger.logger(LogManager.getRootLogger().getName());
    }
}
