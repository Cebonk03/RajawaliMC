/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.command;

import co.aikar.timings.TimingsManager;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class FormattedCommandAlias
extends Command {
    private final String[] formatStrings;
    private static transient /* synthetic */ String VUbtYFQypk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FormattedCommandAlias(@NotNull String alias, @NotNull String[] formatStrings) {
        super(alias);
        this.timings = TimingsManager.getCommandTiming("minecraft", this);
        this.formatStrings = formatStrings;
    }

    @Override
    public boolean execute(@NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String[] args) {
        boolean result = false;
        ArrayList<String> commands = new ArrayList<String>();
        for (String formatString : this.formatStrings) {
            try {
                commands.add(this.buildCommand(sender, formatString, args));
            }
            catch (Throwable throwable) {
                if (throwable instanceof IllegalArgumentException) {
                    sender.sendMessage(throwable.getMessage());
                } else {
                    sender.sendMessage(Component.text("An internal error occurred while attempting to perform this command", (TextColor)NamedTextColor.RED));
                }
                return false;
            }
        }
        for (String command : commands) {
            result |= Bukkit.dispatchCommand(sender, command);
        }
        return result;
    }

    private String buildCommand(@NotNull CommandSender sender, @NotNull String formatString, @NotNull String[] args) {
        if (((String)formatString).contains("$sender")) {
            formatString = ((String)formatString).replaceAll(Pattern.quote("$sender"), Matcher.quoteReplacement(sender.getName()));
        }
        int index = ((String)formatString).indexOf(36);
        while (index != -1) {
            int start = index;
            if (index > 0 && ((String)formatString).charAt(start - 1) == '\\') {
                formatString = ((String)formatString).substring(0, start - 1) + ((String)formatString).substring(start);
                index = ((String)formatString).indexOf(36, index);
                continue;
            }
            boolean required = false;
            if (((String)formatString).charAt(index + 1) == '$') {
                required = true;
                ++index;
            }
            int argStart = ++index;
            while (index < ((String)formatString).length() && FormattedCommandAlias.inRange(((String)formatString).charAt(index) - 48, 0, 9)) {
                ++index;
            }
            if (argStart == index) {
                throw new IllegalArgumentException("Invalid replacement token");
            }
            int position = Integer.parseInt(((String)formatString).substring(argStart, index));
            if (position == 0) {
                throw new IllegalArgumentException("Invalid replacement token");
            }
            --position;
            boolean rest = false;
            if (index < ((String)formatString).length() && ((String)formatString).charAt(index) == '-') {
                rest = true;
            }
            int end = ++index;
            if (required && position >= args.length) {
                throw new IllegalArgumentException("Missing required argument " + (position + 1));
            }
            StringBuilder replacement = new StringBuilder();
            if (rest && position < args.length) {
                for (int i = position; i < args.length; ++i) {
                    if (i != position) {
                        replacement.append(' ');
                    }
                    replacement.append(args[i]);
                }
            } else if (position < args.length) {
                replacement.append(args[position]);
            }
            formatString = ((String)formatString).substring(0, start) + replacement.toString() + ((String)formatString).substring(end);
            index = start + replacement.length();
            index = ((String)formatString).indexOf(36, index);
        }
        return ((String)formatString).trim();
    }

    @Override
    @NotNull
    public String getTimingName() {
        return "Command Forwarder - " + super.getTimingName();
    }

    private static boolean inRange(int i, int j, int k) {
        return i >= j && i <= k;
    }
}

