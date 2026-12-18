// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.logger.slf4j;

import org.slf4j.Marker;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.Component;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

public interface ComponentLogger extends Logger
{
    @NotNull
    default ComponentLogger logger() {
        return logger(CallerClassFinder.callingClassName());
    }
    
    @NotNull
    default ComponentLogger logger(@NotNull final String name) {
        return Handler.logger(Objects.requireNonNull(name, "name"));
    }
    
    @NotNull
    default ComponentLogger logger(@NotNull final Class<?> clazz) {
        return logger(clazz.getName());
    }
    
    void trace(@NotNull final Component msg);
    
    void trace(@NotNull final Component format, @Nullable final Object arg);
    
    void trace(@NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2);
    
    void trace(@NotNull final Component format, @Nullable final Object... arguments);
    
    void trace(@NotNull final Component msg, @Nullable final Throwable t);
    
    void trace(@NotNull final Marker marker, @NotNull final Component msg);
    
    void trace(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg);
    
    void trace(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2);
    
    void trace(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object... argArray);
    
    void trace(@NotNull final Marker marker, @NotNull final Component msg, @Nullable final Throwable t);
    
    void debug(@NotNull final Component msg);
    
    void debug(@NotNull final Component format, @Nullable final Object arg);
    
    void debug(@NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2);
    
    void debug(@NotNull final Component format, @Nullable final Object... arguments);
    
    void debug(@NotNull final Component msg, @Nullable final Throwable t);
    
    void debug(@NotNull final Marker marker, @NotNull final Component msg);
    
    void debug(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg);
    
    void debug(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2);
    
    void debug(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object... arguments);
    
    void debug(@NotNull final Marker marker, @NotNull final Component msg, @Nullable final Throwable t);
    
    void info(@NotNull final Component msg);
    
    void info(@NotNull final Component format, @Nullable final Object arg);
    
    void info(@NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2);
    
    void info(@NotNull final Component format, @Nullable final Object... arguments);
    
    void info(@NotNull final Component msg, @Nullable final Throwable t);
    
    void info(@NotNull final Marker marker, @NotNull final Component msg);
    
    void info(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg);
    
    void info(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2);
    
    void info(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object... arguments);
    
    void info(@NotNull final Marker marker, @NotNull final Component msg, @NotNull final Throwable t);
    
    void warn(@NotNull final Component msg);
    
    void warn(@NotNull final Component format, @Nullable final Object arg);
    
    void warn(@NotNull final Component format, @Nullable final Object... arguments);
    
    void warn(@NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2);
    
    void warn(@NotNull final Component msg, @NotNull final Throwable t);
    
    void warn(@NotNull final Marker marker, @NotNull final Component msg);
    
    void warn(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg);
    
    void warn(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2);
    
    void warn(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object... arguments);
    
    void warn(@NotNull final Marker marker, @NotNull final Component msg, @NotNull final Throwable t);
    
    void error(@NotNull final Component msg);
    
    void error(@NotNull final Component format, @Nullable final Object arg);
    
    void error(@NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2);
    
    void error(@NotNull final Component format, @Nullable final Object... arguments);
    
    void error(@NotNull final Component msg, @NotNull final Throwable t);
    
    void error(@NotNull final Marker marker, @NotNull final Component msg);
    
    void error(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg);
    
    void error(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2);
    
    void error(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object... arguments);
    
    void error(@NotNull final Marker marker, @NotNull final Component msg, @NotNull final Throwable t);
}
