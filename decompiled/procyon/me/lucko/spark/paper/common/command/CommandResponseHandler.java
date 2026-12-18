// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.command;

import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.function.Consumer;
import me.lucko.spark.paper.common.platform.PlatformInfo;
import net.kyori.adventure.text.Component;
import java.lang.ref.WeakReference;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import me.lucko.spark.paper.common.SparkPlatform;
import net.kyori.adventure.text.TextComponent;

public class CommandResponseHandler
{
    private static final TextComponent PREFIX;
    private final SparkPlatform platform;
    private final CommandSender.Data senderData;
    private final WeakReference<CommandSender> sender;
    private String commandPrimaryAlias;
    
    public CommandResponseHandler(final SparkPlatform platform, final CommandSender sender) {
        this.platform = platform;
        this.senderData = sender.toData();
        this.sender = new WeakReference<CommandSender>(sender);
    }
    
    public void setCommandPrimaryAlias(final String commandPrimaryAlias) {
        this.commandPrimaryAlias = commandPrimaryAlias;
    }
    
    public CommandSender.Data senderData() {
        return this.senderData;
    }
    
    private void sendMessage(final CommandSender sender, final Component message) {
        if (sender == null) {
            return;
        }
        if (this.platform.getPlugin().getPlatformInfo().getType() == PlatformInfo.Type.CLIENT) {
            this.platform.getPlugin().executeSync(() -> sender.sendMessage(message));
        }
        else {
            sender.sendMessage(message);
        }
    }
    
    public void allSenders(final Consumer<? super CommandSender> action) {
        if (this.commandPrimaryAlias == null) {
            throw new IllegalStateException("Command alias has not been set!");
        }
        final Set<CommandSender> senders = this.platform.getPlugin().getCommandSenders().filter(s -> {
            final boolean b;
            if (!s.hasPermission("spark")) {
                if (!s.hasPermission("spark." + this.commandPrimaryAlias)) {
                    return b;
                }
            }
            return b;
        }).collect((Collector<? super CommandSender, ?, Set<CommandSender>>)Collectors.toSet());
        final CommandSender sender = this.sender.get();
        if (sender != null) {
            senders.add(sender);
        }
        senders.forEach(action);
    }
    
    public void reply(final Component message) {
        this.sendMessage(this.sender.get(), message);
    }
    
    public void reply(final Iterable<Component> message) {
        final Component joinedMsg = Component.join(JoinConfiguration.separator(Component.newline()), message);
        this.reply(joinedMsg);
    }
    
    public void broadcast(final Component message) {
        if (this.platform.shouldBroadcastResponse()) {
            this.allSenders(sender -> this.sendMessage(sender, message));
        }
        else {
            this.reply(message);
        }
    }
    
    public void broadcast(final Iterable<Component> message) {
        if (this.platform.shouldBroadcastResponse()) {
            final Component joinedMsg = Component.join(JoinConfiguration.separator(Component.newline()), message);
            this.allSenders(sender -> this.sendMessage(sender, joinedMsg));
        }
        else {
            this.reply(message);
        }
    }
    
    public void replyPrefixed(final Component message) {
        this.reply(applyPrefix(message));
    }
    
    public void broadcastPrefixed(final Component message) {
        this.broadcast(applyPrefix(message));
    }
    
    public static Component applyPrefix(final Component message) {
        return CommandResponseHandler.PREFIX.append(message);
    }
    
    static {
        PREFIX = ((ComponentBuilder<TextComponent, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.GRAY)).append(Component.text("[", NamedTextColor.DARK_GRAY))).append(Component.text("\u26a1", NamedTextColor.YELLOW, TextDecoration.BOLD))).append(Component.text("]", NamedTextColor.DARK_GRAY))).append(Component.text(" "))).build();
    }
}
