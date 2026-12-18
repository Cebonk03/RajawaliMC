// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.logger.slf4j;

import org.slf4j.Logger;
import net.kyori.adventure.text.Component;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface ComponentLoggerProvider
{
    @NotNull
    ComponentLogger logger(@NotNull final LoggerHelper helper, @NotNull final String name);
    
    @ApiStatus.NonExtendable
    public interface LoggerHelper
    {
        @NotNull
        Function<Component, String> plainSerializer();
        
        @NotNull
        ComponentLogger delegating(@NotNull final Logger base, @NotNull final Function<Component, String> serializer);
    }
}
