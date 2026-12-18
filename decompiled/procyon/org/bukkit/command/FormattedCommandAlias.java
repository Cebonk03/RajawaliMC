// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Iterator;
import org.bukkit.Bukkit;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import java.util.ArrayList;
import co.aikar.timings.TimingsManager;
import org.jetbrains.annotations.NotNull;

public class FormattedCommandAlias extends Command
{
    private final String[] formatStrings;
    
    public FormattedCommandAlias(@NotNull final String alias, @NotNull final String[] formatStrings) {
        super(alias);
        this.timings = TimingsManager.getCommandTiming("minecraft", this);
        this.formatStrings = formatStrings;
    }
    
    @Override
    public boolean execute(@NotNull final CommandSender sender, @NotNull final String commandLabel, @NotNull final String[] args) {
        boolean result = false;
        final ArrayList<String> commands = new ArrayList<String>();
        for (final String formatString : this.formatStrings) {
            try {
                commands.add(this.buildCommand(sender, formatString, args));
            }
            catch (final Throwable throwable) {
                if (throwable instanceof IllegalArgumentException) {
                    sender.sendMessage(throwable.getMessage());
                }
                else {
                    sender.sendMessage(Component.text("An internal error occurred while attempting to perform this command", NamedTextColor.RED));
                }
                return false;
            }
        }
        for (final String command : commands) {
            result |= Bukkit.dispatchCommand(sender, command);
        }
        return result;
    }
    
    private String buildCommand(@NotNull final CommandSender sender, @NotNull String formatString, @NotNull final String[] args) {
        if (formatString.contains("$sender")) {
            formatString = formatString.replaceAll(Pattern.quote("$sender"), Matcher.quoteReplacement(sender.getName()));
        }
        for (int index = formatString.indexOf(36); index != -1; index = formatString.indexOf(36, index)) {
            final int start = index;
            if (index > 0 && formatString.charAt(start - 1) == '\\') {
                formatString = formatString.substring(0, start - 1) + formatString.substring(start);
            }
            else {
                boolean required = false;
                if (formatString.charAt(index + 1) == '$') {
                    required = true;
                    ++index;
                }
                int argStart;
                for (argStart = ++index; index < formatString.length() && inRange(formatString.charAt(index) - '0', 0, 9); ++index) {}
                if (argStart == index) {
                    throw new IllegalArgumentException("Invalid replacement token");
                }
                int position = Integer.parseInt(formatString.substring(argStart, index));
                if (position == 0) {
                    throw new IllegalArgumentException("Invalid replacement token");
                }
                --position;
                boolean rest = false;
                if (index < formatString.length() && formatString.charAt(index) == '-') {
                    rest = true;
                    ++index;
                }
                final int end = index;
                if (required && position >= args.length) {
                    throw new IllegalArgumentException("Missing required argument " + (position + 1));
                }
                final StringBuilder replacement = new StringBuilder();
                if (rest && position < args.length) {
                    for (int i = position; i < args.length; ++i) {
                        if (i != position) {
                            replacement.append(' ');
                        }
                        replacement.append(args[i]);
                    }
                }
                else if (position < args.length) {
                    replacement.append(args[position]);
                }
                formatString = formatString.substring(0, start) + replacement.toString() + formatString.substring(end);
                index = start + replacement.length();
            }
        }
        return formatString.trim();
    }
    
    @NotNull
    @Override
    public String getTimingName() {
        return "Command Forwarder - " + super.getTimingName();
    }
    
    private static boolean inRange(final int i, final int j, final int k) {
        return i >= j && i <= k;
    }
}
