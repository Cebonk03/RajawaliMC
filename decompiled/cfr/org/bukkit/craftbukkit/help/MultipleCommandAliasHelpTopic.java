/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.help;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.MultipleCommandAlias;
import org.bukkit.help.HelpTopic;

public class MultipleCommandAliasHelpTopic
extends HelpTopic {
    private final MultipleCommandAlias alias;
    private static transient /* synthetic */ String oqSKVdhYXs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MultipleCommandAliasHelpTopic(MultipleCommandAlias alias) {
        this.alias = alias;
        this.name = "/" + alias.getLabel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < alias.getCommands().length; ++i) {
            if (i != 0) {
                sb.append(String.valueOf((Object)ChatColor.GOLD) + " > " + String.valueOf((Object)ChatColor.WHITE));
            }
            sb.append("/");
            sb.append(alias.getCommands()[i].getLabel());
        }
        this.shortText = sb.toString();
        this.fullText = String.valueOf((Object)ChatColor.GOLD) + "Alias for: " + String.valueOf((Object)ChatColor.WHITE) + this.getShortText();
    }

    @Override
    public boolean canSee(CommandSender sender) {
        if (this.amendedPermission == null) {
            if (sender instanceof ConsoleCommandSender) {
                return true;
            }
            for (Command command : this.alias.getCommands()) {
                if (command.testPermissionSilent(sender)) continue;
                return false;
            }
            return true;
        }
        return sender.hasPermission(this.amendedPermission);
    }
}

