/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.help;

import org.bukkit.command.Command;
import org.bukkit.help.HelpTopic;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface HelpTopicFactory<TCommand extends Command> {
    @Nullable
    public HelpTopic createTopic(@NotNull TCommand var1);
}

