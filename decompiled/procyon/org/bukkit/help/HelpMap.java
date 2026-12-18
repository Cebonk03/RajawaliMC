// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.help;

import java.util.List;
import java.util.Collection;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface HelpMap
{
    @Nullable
    HelpTopic getHelpTopic(@NotNull final String p0);
    
    @NotNull
    Collection<HelpTopic> getHelpTopics();
    
    void addTopic(@NotNull final HelpTopic p0);
    
    void clear();
    
    void registerHelpTopicFactory(@NotNull final Class<?> p0, @NotNull final HelpTopicFactory<?> p1);
    
    @NotNull
    List<String> getIgnoredPlugins();
}
