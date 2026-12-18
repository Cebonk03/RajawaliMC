// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.logging;

import org.apache.logging.log4j.core.impl.ExtendedStackTraceElement;
import org.apache.logging.log4j.core.impl.ExtendedClassInfo;
import org.apache.logging.log4j.core.impl.ThrowableProxy;
import org.apache.logging.log4j.core.LogEvent;

public class ExtraClassInfoLogEvent extends DelegateLogEvent
{
    private boolean fixed;
    
    public ExtraClassInfoLogEvent(final LogEvent original) {
        super(original);
    }
    
    @Override
    public ThrowableProxy getThrownProxy() {
        if (this.fixed) {
            return super.getThrownProxy();
        }
        this.rewriteStackTrace(super.getThrownProxy());
        this.fixed = true;
        return super.getThrownProxy();
    }
    
    private void rewriteStackTrace(final ThrowableProxy throwable) {
        final ExtendedStackTraceElement[] stackTrace = throwable.getExtendedStackTrace();
        for (int i = 0; i < stackTrace.length; ++i) {
            final ExtendedClassInfo classInfo = stackTrace[i].getExtraClassInfo();
            if (classInfo.getLocation().equals("?")) {
                final StackTraceElement element = stackTrace[i].getStackTraceElement();
                final String classLoaderName = element.getClassLoaderName();
                if (classLoaderName != null) {
                    stackTrace[i] = new ExtendedStackTraceElement(element, new ExtendedClassInfo(classInfo.getExact(), classLoaderName, "?"));
                }
            }
        }
        if (throwable.getCauseProxy() != null) {
            this.rewriteStackTrace(throwable.getCauseProxy());
        }
        if (throwable.getSuppressedProxies() != null) {
            for (final ThrowableProxy proxy : throwable.getSuppressedProxies()) {
                this.rewriteStackTrace(proxy);
            }
        }
    }
}
