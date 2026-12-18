// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.logger.slf4j;

import org.slf4j.spi.NOPLoggingEventBuilder;
import org.slf4j.spi.LoggingEventBuilder;
import org.jetbrains.annotations.NotNull;
import org.slf4j.event.Level;
import org.slf4j.Marker;
import java.util.Arrays;
import net.kyori.adventure.text.ComponentLike;
import org.jetbrains.annotations.Nullable;
import org.slf4j.spi.LocationAwareLogger;
import net.kyori.adventure.text.Component;
import java.util.function.Function;
import org.slf4j.Logger;

final class WrappingComponentLoggerImpl implements ComponentLogger
{
    private static final String FQCN;
    private final Logger logger;
    private final boolean isLocationAware;
    private final Function<Component, String> serializer;
    
    WrappingComponentLoggerImpl(final Logger backing, final Function<Component, String> serializer) {
        this.serializer = serializer;
        this.logger = backing;
        this.isLocationAware = (backing instanceof LocationAwareLogger);
    }
    
    private String serialize(final Component input) {
        if (input == null) {
            return null;
        }
        return this.serializer.apply(input);
    }
    
    private Object maybeSerialize(@Nullable final Object input) {
        if (input instanceof ComponentLike) {
            return this.serialize(((ComponentLike)input).asComponent());
        }
        return input;
    }
    
    private Object[] maybeSerialize(@Nullable final Object... args) {
        Object[] writable = args;
        for (int i = 0; i < writable.length; ++i) {
            if (writable[i] instanceof ComponentLike) {
                if (writable == args) {
                    writable = Arrays.copyOf(args, args.length);
                }
                writable[i] = this.serialize(((ComponentLike)writable[i]).asComponent());
            }
        }
        if (writable.length > 0 && writable[writable.length - 1] instanceof Throwable) {
            if (writable == args) {
                writable = Arrays.copyOf(args, args.length);
            }
            writable[writable.length - 1] = UnpackedComponentThrowable.unpack((Throwable)writable[writable.length - 1], (Function)this.serializer);
        }
        return writable;
    }
    
    @Override
    public String getName() {
        return this.logger.getName();
    }
    
    @Override
    public boolean isTraceEnabled() {
        return this.logger.isTraceEnabled();
    }
    
    @Override
    public boolean isTraceEnabled(final Marker marker) {
        return this.logger.isTraceEnabled(marker);
    }
    
    @Override
    public boolean isDebugEnabled() {
        return this.logger.isDebugEnabled();
    }
    
    @Override
    public boolean isDebugEnabled(final Marker marker) {
        return this.logger.isDebugEnabled(marker);
    }
    
    @Override
    public boolean isInfoEnabled() {
        return this.logger.isInfoEnabled();
    }
    
    @Override
    public boolean isInfoEnabled(final Marker marker) {
        return this.logger.isInfoEnabled(marker);
    }
    
    @Override
    public boolean isWarnEnabled() {
        return this.logger.isWarnEnabled();
    }
    
    @Override
    public boolean isWarnEnabled(final Marker marker) {
        return this.logger.isWarnEnabled(marker);
    }
    
    @Override
    public boolean isErrorEnabled() {
        return this.logger.isErrorEnabled();
    }
    
    @Override
    public boolean isErrorEnabled(final Marker marker) {
        return this.logger.isErrorEnabled(marker);
    }
    
    @Override
    public boolean isEnabledForLevel(final Level level) {
        return this.logger.isEnabledForLevel(level);
    }
    
    @NotNull
    @Override
    public LoggingEventBuilder makeLoggingEventBuilder(@NotNull final Level level) {
        return this.logger.makeLoggingEventBuilder(level);
    }
    
    @NotNull
    @Override
    public LoggingEventBuilder atLevel(@NotNull final Level level) {
        if (this.logger.isEnabledForLevel(level)) {
            return this.logger.makeLoggingEventBuilder(level);
        }
        return NOPLoggingEventBuilder.singleton();
    }
    
    @Override
    public void trace(@NotNull final String format) {
        if (!this.isTraceEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 0, format, null, null);
        }
        else {
            this.logger.trace(format);
        }
    }
    
    @Override
    public void trace(@NotNull final String format, @Nullable final Object arg) {
        if (!this.isTraceEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 0, format, new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.trace(format, this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void trace(@NotNull final String format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isTraceEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 0, format, new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.trace(format, this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void trace(@NotNull final String format, @Nullable final Object... arguments) {
        if (!this.isTraceEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 0, format, this.maybeSerialize(arguments), null);
        }
        else {
            this.logger.trace(format, this.maybeSerialize(arguments));
        }
    }
    
    @Override
    public void trace(@NotNull final String msg, @Nullable final Throwable t) {
        if (!this.isTraceEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 0, msg, null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.trace(msg, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void trace(@NotNull final Marker marker, @NotNull final String msg) {
        if (!this.isTraceEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 0, msg, null, null);
        }
        else {
            this.logger.trace(marker, msg);
        }
    }
    
    @Override
    public void trace(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object arg) {
        if (!this.isTraceEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 0, format, new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.trace(marker, format, this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void trace(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isTraceEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 0, format, new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.trace(marker, format, this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void trace(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object... argArray) {
        if (!this.isTraceEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 0, format, this.maybeSerialize(argArray), null);
        }
        else {
            this.logger.trace(marker, format, this.maybeSerialize(argArray));
        }
    }
    
    @Override
    public void trace(@NotNull final Marker marker, @NotNull final String msg, @Nullable final Throwable t) {
        if (!this.isTraceEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 0, msg, null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.trace(marker, msg, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void debug(@NotNull final String format) {
        if (!this.isDebugEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 10, format, null, null);
        }
        else {
            this.logger.debug(format);
        }
    }
    
    @Override
    public void debug(@NotNull final String format, @Nullable final Object arg) {
        if (!this.isDebugEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 10, format, new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.debug(format, this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void debug(@NotNull final String format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isDebugEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 10, format, new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.debug(format, this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void debug(@NotNull final String format, @Nullable final Object... arguments) {
        if (!this.isDebugEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 10, format, this.maybeSerialize(arguments), null);
        }
        else {
            this.logger.debug(format, this.maybeSerialize(arguments));
        }
    }
    
    @Override
    public void debug(@NotNull final String msg, @Nullable final Throwable t) {
        if (!this.isDebugEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 10, msg, null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.debug(msg, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void debug(@NotNull final Marker marker, @NotNull final String msg) {
        if (!this.isDebugEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 10, msg, null, null);
        }
        else {
            this.logger.debug(marker, msg);
        }
    }
    
    @Override
    public void debug(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object arg) {
        if (!this.isDebugEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 10, format, new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.debug(marker, format, this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void debug(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isDebugEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 10, format, new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.debug(marker, format, this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void debug(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object... argArray) {
        if (!this.isDebugEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 10, format, this.maybeSerialize(argArray), null);
        }
        else {
            this.logger.debug(marker, format, this.maybeSerialize(argArray));
        }
    }
    
    @Override
    public void debug(@NotNull final Marker marker, @NotNull final String msg, @Nullable final Throwable t) {
        if (!this.isDebugEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 10, msg, null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.debug(marker, msg, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void info(@NotNull final String format) {
        if (!this.isInfoEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 20, format, null, null);
        }
        else {
            this.logger.info(format);
        }
    }
    
    @Override
    public void info(@NotNull final String format, @Nullable final Object arg) {
        if (!this.isInfoEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 20, format, new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.info(format, this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void info(@NotNull final String format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isInfoEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 20, format, new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.info(format, this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void info(@NotNull final String format, @Nullable final Object... arguments) {
        if (!this.isInfoEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 20, format, this.maybeSerialize(arguments), null);
        }
        else {
            this.logger.info(format, this.maybeSerialize(arguments));
        }
    }
    
    @Override
    public void info(@NotNull final String msg, @Nullable final Throwable t) {
        if (!this.isInfoEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 20, msg, null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.info(msg, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void info(@NotNull final Marker marker, @NotNull final String msg) {
        if (!this.isInfoEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 20, msg, null, null);
        }
        else {
            this.logger.info(marker, msg);
        }
    }
    
    @Override
    public void info(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object arg) {
        if (!this.isInfoEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 20, format, new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.info(marker, format, this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void info(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isInfoEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 20, format, new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.info(marker, format, this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void info(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object... argArray) {
        if (!this.isInfoEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 20, format, this.maybeSerialize(argArray), null);
        }
        else {
            this.logger.info(marker, format, this.maybeSerialize(argArray));
        }
    }
    
    @Override
    public void info(@NotNull final Marker marker, @NotNull final String msg, @Nullable final Throwable t) {
        if (!this.isInfoEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 20, msg, null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.info(marker, msg, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void warn(@NotNull final String format) {
        if (!this.isWarnEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 30, format, null, null);
        }
        else {
            this.logger.warn(format);
        }
    }
    
    @Override
    public void warn(@NotNull final String format, @Nullable final Object arg) {
        if (!this.isWarnEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 30, format, new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.warn(format, this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void warn(@NotNull final String format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isWarnEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 30, format, new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.warn(format, this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void warn(@NotNull final String format, @Nullable final Object... arguments) {
        if (!this.isWarnEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 30, format, this.maybeSerialize(arguments), null);
        }
        else {
            this.logger.warn(format, this.maybeSerialize(arguments));
        }
    }
    
    @Override
    public void warn(@NotNull final String msg, @Nullable final Throwable t) {
        if (!this.isWarnEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 30, msg, null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.warn(msg, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void warn(@NotNull final Marker marker, @NotNull final String msg) {
        if (!this.isWarnEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 30, msg, null, null);
        }
        else {
            this.logger.warn(marker, msg);
        }
    }
    
    @Override
    public void warn(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object arg) {
        if (!this.isWarnEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 30, format, new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.warn(marker, format, this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void warn(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isWarnEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 30, format, new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.warn(marker, format, this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void warn(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object... argArray) {
        if (!this.isWarnEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 30, format, this.maybeSerialize(argArray), null);
        }
        else {
            this.logger.warn(marker, format, this.maybeSerialize(argArray));
        }
    }
    
    @Override
    public void warn(@NotNull final Marker marker, @NotNull final String msg, @Nullable final Throwable t) {
        if (!this.isWarnEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 30, msg, null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.warn(marker, msg, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void error(@NotNull final String format) {
        if (!this.isErrorEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 40, format, null, null);
        }
        else {
            this.logger.error(format);
        }
    }
    
    @Override
    public void error(@NotNull final String format, @Nullable final Object arg) {
        if (!this.isErrorEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 40, format, new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.error(format, this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void error(@NotNull final String format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isErrorEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 40, format, new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.error(format, this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void error(@NotNull final String format, @Nullable final Object... arguments) {
        if (!this.isErrorEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 40, format, this.maybeSerialize(arguments), null);
        }
        else {
            this.logger.error(format, this.maybeSerialize(arguments));
        }
    }
    
    @Override
    public void error(@NotNull final String msg, @Nullable final Throwable t) {
        if (!this.isErrorEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 40, msg, null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.error(msg, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void error(@NotNull final Marker marker, @NotNull final String msg) {
        if (!this.isErrorEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 40, msg, null, null);
        }
        else {
            this.logger.error(marker, msg);
        }
    }
    
    @Override
    public void error(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object arg) {
        if (!this.isErrorEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 40, format, new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.error(marker, format, this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void error(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isErrorEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 40, format, new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.error(marker, format, this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void error(@NotNull final Marker marker, @NotNull final String format, @Nullable final Object... argArray) {
        if (!this.isErrorEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 40, format, this.maybeSerialize(argArray), null);
        }
        else {
            this.logger.error(marker, format, this.maybeSerialize(argArray));
        }
    }
    
    @Override
    public void error(@NotNull final Marker marker, @NotNull final String msg, @Nullable final Throwable t) {
        if (!this.isErrorEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 40, msg, null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.error(marker, msg, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void trace(@NotNull final Component format) {
        if (!this.isTraceEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 0, this.serialize(format), null, null);
        }
        else {
            this.logger.trace(this.serialize(format));
        }
    }
    
    @Override
    public void trace(@NotNull final Component format, @Nullable final Object arg) {
        if (!this.isTraceEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 0, this.serialize(format), new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.trace(this.serialize(format), this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void trace(@NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isTraceEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 0, this.serialize(format), new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.trace(this.serialize(format), this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void trace(@NotNull final Component format, @Nullable final Object... arguments) {
        if (!this.isTraceEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 0, this.serialize(format), this.maybeSerialize(arguments), null);
        }
        else {
            this.logger.trace(this.serialize(format), this.maybeSerialize(arguments));
        }
    }
    
    @Override
    public void trace(@NotNull final Component msg, @Nullable final Throwable t) {
        if (!this.isTraceEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 0, this.serialize(msg), null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.trace(this.serialize(msg), UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void trace(@NotNull final Marker marker, @NotNull final Component msg) {
        if (!this.isTraceEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 0, this.serialize(msg), null, null);
        }
        else {
            this.logger.trace(marker, this.serialize(msg));
        }
    }
    
    @Override
    public void trace(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg) {
        if (!this.isTraceEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 0, this.serialize(format), new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.trace(marker, this.serialize(format), this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void trace(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isTraceEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 0, this.serialize(format), new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.trace(marker, this.serialize(format), this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void trace(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object... argArray) {
        if (!this.isTraceEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 0, this.serialize(format), this.maybeSerialize(argArray), null);
        }
        else {
            this.logger.trace(marker, this.serialize(format), this.maybeSerialize(argArray));
        }
    }
    
    @Override
    public void trace(@NotNull final Marker marker, @NotNull final Component msg, @Nullable final Throwable t) {
        if (!this.isTraceEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 0, this.serialize(msg), null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.trace(marker, this.serialize(msg), UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void debug(@NotNull final Component format) {
        if (!this.isDebugEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 10, this.serialize(format), null, null);
        }
        else {
            this.logger.debug(this.serialize(format));
        }
    }
    
    @Override
    public void debug(@NotNull final Component format, @Nullable final Object arg) {
        if (!this.isDebugEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 10, this.serialize(format), new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.debug(this.serialize(format), this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void debug(@NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isDebugEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 10, this.serialize(format), new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.debug(this.serialize(format), this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void debug(@NotNull final Component format, @Nullable final Object... arguments) {
        if (!this.isDebugEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 10, this.serialize(format), this.maybeSerialize(arguments), null);
        }
        else {
            this.logger.debug(this.serialize(format), this.maybeSerialize(arguments));
        }
    }
    
    @Override
    public void debug(@NotNull final Component msg, @Nullable final Throwable t) {
        if (!this.isDebugEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 10, this.serialize(msg), null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.debug(this.serialize(msg), UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void debug(@NotNull final Marker marker, @NotNull final Component msg) {
        if (!this.isDebugEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 10, this.serialize(msg), null, null);
        }
        else {
            this.logger.debug(marker, this.serialize(msg));
        }
    }
    
    @Override
    public void debug(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg) {
        if (!this.isDebugEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 10, this.serialize(format), new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.debug(marker, this.serialize(format), this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void debug(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isDebugEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 10, this.serialize(format), new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.debug(marker, this.serialize(format), this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void debug(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object... argArray) {
        if (!this.isDebugEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 10, this.serialize(format), this.maybeSerialize(argArray), null);
        }
        else {
            this.logger.debug(marker, this.serialize(format), this.maybeSerialize(argArray));
        }
    }
    
    @Override
    public void debug(@NotNull final Marker marker, @NotNull final Component msg, @Nullable final Throwable t) {
        if (!this.isDebugEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 10, this.serialize(msg), null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.debug(marker, this.serialize(msg), UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void info(@NotNull final Component format) {
        if (!this.isInfoEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 20, this.serialize(format), null, null);
        }
        else {
            this.logger.info(this.serialize(format));
        }
    }
    
    @Override
    public void info(@NotNull final Component format, @Nullable final Object arg) {
        if (!this.isInfoEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 20, this.serialize(format), new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.info(this.serialize(format), this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void info(@NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isInfoEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 20, this.serialize(format), new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.info(this.serialize(format), this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void info(@NotNull final Component format, @Nullable final Object... arguments) {
        if (!this.isInfoEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 20, this.serialize(format), this.maybeSerialize(arguments), null);
        }
        else {
            this.logger.info(this.serialize(format), this.maybeSerialize(arguments));
        }
    }
    
    @Override
    public void info(@NotNull final Component msg, @Nullable final Throwable t) {
        if (!this.isInfoEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 20, this.serialize(msg), null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.info(this.serialize(msg), UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void info(@NotNull final Marker marker, @NotNull final Component msg) {
        if (!this.isInfoEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 20, this.serialize(msg), null, null);
        }
        else {
            this.logger.info(marker, this.serialize(msg));
        }
    }
    
    @Override
    public void info(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg) {
        if (!this.isInfoEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 20, this.serialize(format), new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.info(marker, this.serialize(format), this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void info(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isInfoEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 20, this.serialize(format), new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.info(marker, this.serialize(format), this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void info(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object... argArray) {
        if (!this.isInfoEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 20, this.serialize(format), this.maybeSerialize(argArray), null);
        }
        else {
            this.logger.info(marker, this.serialize(format), this.maybeSerialize(argArray));
        }
    }
    
    @Override
    public void info(@NotNull final Marker marker, @NotNull final Component msg, @Nullable final Throwable t) {
        if (!this.isInfoEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 20, this.serialize(msg), null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.info(marker, this.serialize(msg), UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void warn(@NotNull final Component format) {
        if (!this.isWarnEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 30, this.serialize(format), null, null);
        }
        else {
            this.logger.warn(this.serialize(format));
        }
    }
    
    @Override
    public void warn(@NotNull final Component format, @Nullable final Object arg) {
        if (!this.isWarnEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 30, this.serialize(format), new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.warn(this.serialize(format), this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void warn(@NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isWarnEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 30, this.serialize(format), new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.warn(this.serialize(format), this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void warn(@NotNull final Component format, @Nullable final Object... arguments) {
        if (!this.isWarnEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 30, this.serialize(format), this.maybeSerialize(arguments), null);
        }
        else {
            this.logger.warn(this.serialize(format), this.maybeSerialize(arguments));
        }
    }
    
    @Override
    public void warn(@NotNull final Component msg, @Nullable final Throwable t) {
        if (!this.isWarnEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 30, this.serialize(msg), null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.warn(this.serialize(msg), UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void warn(@NotNull final Marker marker, @NotNull final Component msg) {
        if (!this.isWarnEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 30, this.serialize(msg), null, null);
        }
        else {
            this.logger.warn(marker, this.serialize(msg));
        }
    }
    
    @Override
    public void warn(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg) {
        if (!this.isWarnEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 30, this.serialize(format), new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.warn(marker, this.serialize(format), this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void warn(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isWarnEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 30, this.serialize(format), new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.warn(marker, this.serialize(format), this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void warn(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object... argArray) {
        if (!this.isWarnEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 30, this.serialize(format), this.maybeSerialize(argArray), null);
        }
        else {
            this.logger.warn(marker, this.serialize(format), this.maybeSerialize(argArray));
        }
    }
    
    @Override
    public void warn(@NotNull final Marker marker, @NotNull final Component msg, @Nullable final Throwable t) {
        if (!this.isWarnEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 30, this.serialize(msg), null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.warn(marker, this.serialize(msg), UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void error(@NotNull final Component format) {
        if (!this.isErrorEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 40, this.serialize(format), null, null);
        }
        else {
            this.logger.error(this.serialize(format));
        }
    }
    
    @Override
    public void error(@NotNull final Component format, @Nullable final Object arg) {
        if (!this.isErrorEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 40, this.serialize(format), new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.error(this.serialize(format), this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void error(@NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isErrorEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 40, this.serialize(format), new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.error(this.serialize(format), this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void error(@NotNull final Component format, @Nullable final Object... arguments) {
        if (!this.isErrorEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 40, this.serialize(format), this.maybeSerialize(arguments), null);
        }
        else {
            this.logger.error(this.serialize(format), this.maybeSerialize(arguments));
        }
    }
    
    @Override
    public void error(@NotNull final Component msg, @Nullable final Throwable t) {
        if (!this.isErrorEnabled()) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(null, WrappingComponentLoggerImpl.FQCN, 40, this.serialize(msg), null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.error(this.serialize(msg), UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    @Override
    public void error(@NotNull final Marker marker, @NotNull final Component msg) {
        if (!this.isErrorEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 40, this.serialize(msg), null, null);
        }
        else {
            this.logger.error(marker, this.serialize(msg));
        }
    }
    
    @Override
    public void error(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg) {
        if (!this.isErrorEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 40, this.serialize(format), new Object[] { this.maybeSerialize(arg) }, null);
        }
        else {
            this.logger.error(marker, this.serialize(format), this.maybeSerialize(arg));
        }
    }
    
    @Override
    public void error(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object arg1, @Nullable final Object arg2) {
        if (!this.isErrorEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 40, this.serialize(format), new Object[] { this.maybeSerialize(arg1), this.maybeSerialize(arg2) }, null);
        }
        else {
            this.logger.error(marker, this.serialize(format), this.maybeSerialize(arg1), this.maybeSerialize(arg2));
        }
    }
    
    @Override
    public void error(@NotNull final Marker marker, @NotNull final Component format, @Nullable final Object... argArray) {
        if (!this.isErrorEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 40, this.serialize(format), this.maybeSerialize(argArray), null);
        }
        else {
            this.logger.error(marker, this.serialize(format), this.maybeSerialize(argArray));
        }
    }
    
    @Override
    public void error(@NotNull final Marker marker, @NotNull final Component msg, @Nullable final Throwable t) {
        if (!this.isErrorEnabled(marker)) {
            return;
        }
        if (this.isLocationAware) {
            ((LocationAwareLogger)this.logger).log(marker, WrappingComponentLoggerImpl.FQCN, 40, this.serialize(msg), null, UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
        else {
            this.logger.error(marker, this.serialize(msg), UnpackedComponentThrowable.unpack(t, (Function)this.serializer));
        }
    }
    
    static {
        FQCN = WrappingComponentLoggerImpl.class.getName();
    }
}
