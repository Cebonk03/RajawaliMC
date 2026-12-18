// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import java.util.Map;
import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public interface CommandMap
{
    void registerAll(@NotNull final String p0, @NotNull final List<Command> p1);
    
    boolean register(@NotNull final String p0, @NotNull final String p1, @NotNull final Command p2);
    
    boolean register(@NotNull final String p0, @NotNull final Command p1);
    
    boolean dispatch(@NotNull final CommandSender p0, @NotNull final String p1) throws CommandException;
    
    void clearCommands();
    
    @Nullable
    Command getCommand(@NotNull final String p0);
    
    @Nullable
    List<String> tabComplete(@NotNull final CommandSender p0, @NotNull final String p1) throws IllegalArgumentException;
    
    @Nullable
    List<String> tabComplete(@NotNull final CommandSender p0, @NotNull final String p1, @Nullable final Location p2) throws IllegalArgumentException;
    
    @NotNull
    Map<String, Command> getKnownCommands();
}
