// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import org.bukkit.Bukkit;
import org.bukkit.command.RemoteConsoleCommandSender;
import org.bukkit.command.ConsoleCommandSender;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.identity.Identity;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.command.CommandSender;
import java.util.List;
import org.bukkit.command.MessageCommandSender;
import net.kyori.adventure.audience.ForwardingAudience;

@Deprecated(forRemoval = true)
public class TimingsReportListener implements ForwardingAudience, MessageCommandSender
{
    private final List<CommandSender> senders;
    private final Runnable onDone;
    private String timingsURL;
    
    public TimingsReportListener(@NotNull final CommandSender senders) {
        this(senders, null);
    }
    
    public TimingsReportListener(@NotNull final CommandSender sender, @Nullable final Runnable onDone) {
        this(Lists.newArrayList(sender), onDone);
    }
    
    public TimingsReportListener(@NotNull final List<CommandSender> senders) {
        this(senders, null);
    }
    
    public TimingsReportListener(@NotNull final List<CommandSender> senders, @Nullable final Runnable onDone) {
        Preconditions.checkNotNull(senders);
        Preconditions.checkArgument(!senders.isEmpty(), (Object)"senders is empty");
        this.senders = (List<CommandSender>)Lists.newArrayList((Iterable<?>)senders);
        this.onDone = onDone;
    }
    
    @Nullable
    public String getTimingsURL() {
        return this.timingsURL;
    }
    
    public void done() {
        this.done(null);
    }
    
    public void done(@Nullable final String url) {
        this.timingsURL = url;
        if (this.onDone != null) {
            this.onDone.run();
        }
        for (final CommandSender sender : this.senders) {
            if (sender instanceof final TimingsReportListener timingsReportListener) {
                timingsReportListener.done();
            }
        }
    }
    
    @Override
    public void sendMessage(@NotNull final Identity source, @NotNull final Component message, @NotNull final MessageType type) {
        super.sendMessage(source, message, type);
    }
    
    @NotNull
    @Override
    public Iterable<? extends Audience> audiences() {
        return this.senders;
    }
    
    @Override
    public void sendMessage(@NotNull final String message) {
        this.senders.forEach(sender -> sender.sendMessage(message));
    }
    
    public void addConsoleIfNeeded() {
        boolean hasConsole = false;
        for (final CommandSender sender : this.senders) {
            if (sender instanceof ConsoleCommandSender || sender instanceof RemoteConsoleCommandSender) {
                hasConsole = true;
            }
        }
        if (!hasConsole) {
            this.senders.add(Bukkit.getConsoleSender());
        }
    }
}
