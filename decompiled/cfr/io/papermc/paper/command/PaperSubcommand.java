/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command;

import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public interface PaperSubcommand {
    public boolean execute(CommandSender var1, String var2, String[] var3);

    default public List<String> tabComplete(CommandSender sender, String subCommand, String[] args) {
        return Collections.emptyList();
    }

    default public boolean tabCompletes() {
        return true;
    }
}

