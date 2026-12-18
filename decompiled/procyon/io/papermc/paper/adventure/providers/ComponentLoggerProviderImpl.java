// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure.providers;

import net.kyori.adventure.translation.GlobalTranslator;
import java.util.Locale;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.slf4j.LoggerFactory;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.logger.slf4j.ComponentLoggerProvider;

public class ComponentLoggerProviderImpl implements ComponentLoggerProvider
{
    @NotNull
    @Override
    public ComponentLogger logger(@NotNull final LoggerHelper helper, @NotNull final String name) {
        return helper.delegating(LoggerFactory.getLogger(name), this::serialize);
    }
    
    private String serialize(final Component message) {
        return PaperAdventure.ANSI_SERIALIZER.serialize(GlobalTranslator.render(message, Locale.getDefault()));
    }
}
