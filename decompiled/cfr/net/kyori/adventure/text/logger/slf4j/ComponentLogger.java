/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.logger.slf4j;

import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.logger.slf4j.CallerClassFinder;
import net.kyori.adventure.text.logger.slf4j.Handler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.Marker;

public interface ComponentLogger
extends Logger {
    @NotNull
    public static ComponentLogger logger() {
        return ComponentLogger.logger(CallerClassFinder.callingClassName());
    }

    @NotNull
    public static ComponentLogger logger(@NotNull String name) {
        return Handler.logger(Objects.requireNonNull(name, "name"));
    }

    @NotNull
    public static ComponentLogger logger(@NotNull Class<?> clazz) {
        return ComponentLogger.logger(clazz.getName());
    }

    public void trace(@NotNull Component var1);

    public void trace(@NotNull Component var1, @Nullable Object var2);

    public void trace(@NotNull Component var1, @Nullable Object var2, @Nullable Object var3);

    public void trace(@NotNull Component var1, Object ... var2);

    public void trace(@NotNull Component var1, @Nullable Throwable var2);

    public void trace(@NotNull Marker var1, @NotNull Component var2);

    public void trace(@NotNull Marker var1, @NotNull Component var2, @Nullable Object var3);

    public void trace(@NotNull Marker var1, @NotNull Component var2, @Nullable Object var3, @Nullable Object var4);

    public void trace(@NotNull Marker var1, @NotNull Component var2, Object ... var3);

    public void trace(@NotNull Marker var1, @NotNull Component var2, @Nullable Throwable var3);

    public void debug(@NotNull Component var1);

    public void debug(@NotNull Component var1, @Nullable Object var2);

    public void debug(@NotNull Component var1, @Nullable Object var2, @Nullable Object var3);

    public void debug(@NotNull Component var1, Object ... var2);

    public void debug(@NotNull Component var1, @Nullable Throwable var2);

    public void debug(@NotNull Marker var1, @NotNull Component var2);

    public void debug(@NotNull Marker var1, @NotNull Component var2, @Nullable Object var3);

    public void debug(@NotNull Marker var1, @NotNull Component var2, @Nullable Object var3, @Nullable Object var4);

    public void debug(@NotNull Marker var1, @NotNull Component var2, Object ... var3);

    public void debug(@NotNull Marker var1, @NotNull Component var2, @Nullable Throwable var3);

    public void info(@NotNull Component var1);

    public void info(@NotNull Component var1, @Nullable Object var2);

    public void info(@NotNull Component var1, @Nullable Object var2, @Nullable Object var3);

    public void info(@NotNull Component var1, Object ... var2);

    public void info(@NotNull Component var1, @Nullable Throwable var2);

    public void info(@NotNull Marker var1, @NotNull Component var2);

    public void info(@NotNull Marker var1, @NotNull Component var2, @Nullable Object var3);

    public void info(@NotNull Marker var1, @NotNull Component var2, @Nullable Object var3, @Nullable Object var4);

    public void info(@NotNull Marker var1, @NotNull Component var2, Object ... var3);

    public void info(@NotNull Marker var1, @NotNull Component var2, @NotNull Throwable var3);

    public void warn(@NotNull Component var1);

    public void warn(@NotNull Component var1, @Nullable Object var2);

    public void warn(@NotNull Component var1, Object ... var2);

    public void warn(@NotNull Component var1, @Nullable Object var2, @Nullable Object var3);

    public void warn(@NotNull Component var1, @NotNull Throwable var2);

    public void warn(@NotNull Marker var1, @NotNull Component var2);

    public void warn(@NotNull Marker var1, @NotNull Component var2, @Nullable Object var3);

    public void warn(@NotNull Marker var1, @NotNull Component var2, @Nullable Object var3, @Nullable Object var4);

    public void warn(@NotNull Marker var1, @NotNull Component var2, Object ... var3);

    public void warn(@NotNull Marker var1, @NotNull Component var2, @NotNull Throwable var3);

    public void error(@NotNull Component var1);

    public void error(@NotNull Component var1, @Nullable Object var2);

    public void error(@NotNull Component var1, @Nullable Object var2, @Nullable Object var3);

    public void error(@NotNull Component var1, Object ... var2);

    public void error(@NotNull Component var1, @NotNull Throwable var2);

    public void error(@NotNull Marker var1, @NotNull Component var2);

    public void error(@NotNull Marker var1, @NotNull Component var2, @Nullable Object var3);

    public void error(@NotNull Marker var1, @NotNull Component var2, @Nullable Object var3, @Nullable Object var4);

    public void error(@NotNull Marker var1, @NotNull Component var2, Object ... var3);

    public void error(@NotNull Marker var1, @NotNull Component var2, @NotNull Throwable var3);
}

