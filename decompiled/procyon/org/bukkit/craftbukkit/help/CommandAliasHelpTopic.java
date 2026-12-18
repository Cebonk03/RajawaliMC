// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.help;

import org.bukkit.command.CommandSender;
import org.bukkit.ChatColor;
import com.google.common.base.Preconditions;
import org.bukkit.help.HelpMap;
import org.bukkit.help.HelpTopic;

public class CommandAliasHelpTopic extends HelpTopic
{
    private final String aliasFor;
    private final HelpMap helpMap;
    
    public CommandAliasHelpTopic(final String alias, final String aliasFor, final HelpMap helpMap) {
        this.aliasFor = (aliasFor.startsWith("/") ? aliasFor : ("/" + aliasFor));
        this.helpMap = helpMap;
        this.name = (alias.startsWith("/") ? alias : ("/" + alias));
        Preconditions.checkArgument(!this.name.equals(this.aliasFor), "Command %s cannot be alias for itself", this.name);
        this.shortText = String.valueOf(ChatColor.YELLOW) + "Alias for " + String.valueOf(ChatColor.WHITE) + this.aliasFor;
    }
    
    @Override
    public String getFullText(final CommandSender forWho) {
        Preconditions.checkArgument(forWho != null, (Object)"CommandServer forWho cannot be null");
        final StringBuilder sb = new StringBuilder(this.shortText);
        final HelpTopic aliasForTopic = this.helpMap.getHelpTopic(this.aliasFor);
        if (aliasForTopic != null) {
            sb.append("\n");
            sb.append(aliasForTopic.getFullText(forWho));
        }
        return sb.toString();
    }
    
    @Override
    public boolean canSee(final CommandSender commandSender) {
        Preconditions.checkArgument(commandSender != null, (Object)"CommandServer cannot be null");
        if (this.amendedPermission == null) {
            final HelpTopic aliasForTopic = this.helpMap.getHelpTopic(this.aliasFor);
            return aliasForTopic != null && aliasForTopic.canSee(commandSender);
        }
        return commandSender.hasPermission(this.amendedPermission);
    }
}
