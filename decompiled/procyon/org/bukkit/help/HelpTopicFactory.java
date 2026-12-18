// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.help;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.command.Command;

public interface HelpTopicFactory<TCommand extends Command>
{
    @Nullable
    HelpTopic createTopic(@NotNull final TCommand p0);
}
