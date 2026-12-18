// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import com.google.common.collect.ImmutableList;
import org.bukkit.util.StringUtil;
import java.util.ArrayList;
import com.google.common.base.Preconditions;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import org.bukkit.command.defaults.BukkitCommand;

@Deprecated(forRemoval = true)
public class TimingsCommand extends BukkitCommand
{
    private static final List<String> TIMINGS_SUBCOMMANDS;
    private long lastResetAttempt;
    
    public TimingsCommand(@NotNull final String name) {
        super(name);
        this.lastResetAttempt = 0L;
        this.description = "Manages Spigot Timings data to see performance of the server.";
        this.usageMessage = "/timings <reset|report|on|off|verbon|verboff>";
        this.setPermission("bukkit.command.timings");
    }
    
    @Override
    public boolean execute(@NotNull final CommandSender sender, @NotNull final String currentAlias, @NotNull final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        sender.sendMessage(Timings.deprecationMessage());
        return true;
    }
    
    @NotNull
    @Override
    public List<String> tabComplete(@NotNull final CommandSender sender, @NotNull final String alias, @NotNull final String[] args) {
        Preconditions.checkNotNull(sender, (Object)"Sender cannot be null");
        Preconditions.checkNotNull(args, (Object)"Arguments cannot be null");
        Preconditions.checkNotNull(alias, (Object)"Alias cannot be null");
        if (args.length == 1) {
            return StringUtil.copyPartialMatches(args[0], TimingsCommand.TIMINGS_SUBCOMMANDS, new ArrayList(TimingsCommand.TIMINGS_SUBCOMMANDS.size()));
        }
        return (List<String>)ImmutableList.of();
    }
    
    static {
        TIMINGS_SUBCOMMANDS = ImmutableList.of("report", "reset", "on", "off", "paste", "verbon", "verboff");
    }
}
