/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.logger.slf4j;

import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

@ApiStatus.Internal
public interface ComponentLoggerProvider {
    @NotNull
    public ComponentLogger logger(@NotNull LoggerHelper var1, @NotNull String var2);

    @ApiStatus.NonExtendable
    public static interface LoggerHelper {
        @NotNull
        public Function<Component, String> plainSerializer();

        @NotNull
        public ComponentLogger delegating(@NotNull Logger var1, @NotNull Function<Component, String> var2);
    }
}

