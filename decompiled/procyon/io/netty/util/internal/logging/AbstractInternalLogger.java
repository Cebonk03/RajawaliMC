// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util.internal.logging;

import io.netty.util.internal.StringUtil;
import java.io.ObjectStreamException;
import io.netty.util.internal.ObjectUtil;
import java.io.Serializable;

public abstract class AbstractInternalLogger implements InternalLogger, Serializable
{
    private static final long serialVersionUID = -6382972526573193470L;
    static final String EXCEPTION_MESSAGE = "Unexpected exception:";
    private final String name;
    
    protected AbstractInternalLogger(final String name) {
        this.name = ObjectUtil.checkNotNull(name, "name");
    }
    
    @Override
    public String name() {
        return this.name;
    }
    
    @Override
    public boolean isEnabled(final InternalLogLevel level) {
        switch (AbstractInternalLogger.AbstractInternalLogger$1.$SwitchMap$io$netty$util$internal$logging$InternalLogLevel[level.ordinal()]) {
            case 1: {
                return this.isTraceEnabled();
            }
            case 2: {
                return this.isDebugEnabled();
            }
            case 3: {
                return this.isInfoEnabled();
            }
            case 4: {
                return this.isWarnEnabled();
            }
            case 5: {
                return this.isErrorEnabled();
            }
            default: {
                throw new Error("Unexpected log level: " + level);
            }
        }
    }
    
    @Override
    public void trace(final Throwable t) {
        this.trace("Unexpected exception:", t);
    }
    
    @Override
    public void debug(final Throwable t) {
        this.debug("Unexpected exception:", t);
    }
    
    @Override
    public void info(final Throwable t) {
        this.info("Unexpected exception:", t);
    }
    
    @Override
    public void warn(final Throwable t) {
        this.warn("Unexpected exception:", t);
    }
    
    @Override
    public void error(final Throwable t) {
        this.error("Unexpected exception:", t);
    }
    
    @Override
    public void log(final InternalLogLevel level, final String msg, final Throwable cause) {
        switch (AbstractInternalLogger.AbstractInternalLogger$1.$SwitchMap$io$netty$util$internal$logging$InternalLogLevel[level.ordinal()]) {
            case 1: {
                this.trace(msg, cause);
                break;
            }
            case 2: {
                this.debug(msg, cause);
                break;
            }
            case 3: {
                this.info(msg, cause);
                break;
            }
            case 4: {
                this.warn(msg, cause);
                break;
            }
            case 5: {
                this.error(msg, cause);
                break;
            }
            default: {
                throw new Error("Unexpected log level: " + level);
            }
        }
    }
    
    @Override
    public void log(final InternalLogLevel level, final Throwable cause) {
        switch (AbstractInternalLogger.AbstractInternalLogger$1.$SwitchMap$io$netty$util$internal$logging$InternalLogLevel[level.ordinal()]) {
            case 1: {
                this.trace(cause);
                break;
            }
            case 2: {
                this.debug(cause);
                break;
            }
            case 3: {
                this.info(cause);
                break;
            }
            case 4: {
                this.warn(cause);
                break;
            }
            case 5: {
                this.error(cause);
                break;
            }
            default: {
                throw new Error("Unexpected log level: " + level);
            }
        }
    }
    
    @Override
    public void log(final InternalLogLevel level, final String msg) {
        switch (AbstractInternalLogger.AbstractInternalLogger$1.$SwitchMap$io$netty$util$internal$logging$InternalLogLevel[level.ordinal()]) {
            case 1: {
                this.trace(msg);
                break;
            }
            case 2: {
                this.debug(msg);
                break;
            }
            case 3: {
                this.info(msg);
                break;
            }
            case 4: {
                this.warn(msg);
                break;
            }
            case 5: {
                this.error(msg);
                break;
            }
            default: {
                throw new Error("Unexpected log level: " + level);
            }
        }
    }
    
    @Override
    public void log(final InternalLogLevel level, final String format, final Object arg) {
        switch (AbstractInternalLogger.AbstractInternalLogger$1.$SwitchMap$io$netty$util$internal$logging$InternalLogLevel[level.ordinal()]) {
            case 1: {
                this.trace(format, arg);
                break;
            }
            case 2: {
                this.debug(format, arg);
                break;
            }
            case 3: {
                this.info(format, arg);
                break;
            }
            case 4: {
                this.warn(format, arg);
                break;
            }
            case 5: {
                this.error(format, arg);
                break;
            }
            default: {
                throw new Error("Unexpected log level: " + level);
            }
        }
    }
    
    @Override
    public void log(final InternalLogLevel level, final String format, final Object argA, final Object argB) {
        switch (AbstractInternalLogger.AbstractInternalLogger$1.$SwitchMap$io$netty$util$internal$logging$InternalLogLevel[level.ordinal()]) {
            case 1: {
                this.trace(format, argA, argB);
                break;
            }
            case 2: {
                this.debug(format, argA, argB);
                break;
            }
            case 3: {
                this.info(format, argA, argB);
                break;
            }
            case 4: {
                this.warn(format, argA, argB);
                break;
            }
            case 5: {
                this.error(format, argA, argB);
                break;
            }
            default: {
                throw new Error("Unexpected log level: " + level);
            }
        }
    }
    
    @Override
    public void log(final InternalLogLevel level, final String format, final Object... arguments) {
        switch (AbstractInternalLogger.AbstractInternalLogger$1.$SwitchMap$io$netty$util$internal$logging$InternalLogLevel[level.ordinal()]) {
            case 1: {
                this.trace(format, arguments);
                break;
            }
            case 2: {
                this.debug(format, arguments);
                break;
            }
            case 3: {
                this.info(format, arguments);
                break;
            }
            case 4: {
                this.warn(format, arguments);
                break;
            }
            case 5: {
                this.error(format, arguments);
                break;
            }
            default: {
                throw new Error("Unexpected log level: " + level);
            }
        }
    }
    
    protected Object readResolve() throws ObjectStreamException {
        return InternalLoggerFactory.getInstance(this.name());
    }
    
    @Override
    public String toString() {
        return StringUtil.simpleClassName(this) + '(' + this.name() + ')';
    }
}
