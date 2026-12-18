// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.logging;

import java.lang.invoke.VarHandle;
import java.lang.invoke.MethodHandles;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.impl.ThrowableProxy;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.core.LogEvent;
import java.lang.invoke.MethodHandle;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.appender.rewrite.RewritePolicy;

@Plugin(name = "StacktraceDeobfuscatingRewritePolicy", category = "Core", elementType = "rewritePolicy", printObject = true)
public final class StacktraceDeobfuscatingRewritePolicy implements RewritePolicy
{
    private static final MethodHandle DEOBFUSCATE_THROWABLE;
    
    private StacktraceDeobfuscatingRewritePolicy() {
    }
    
    @Override
    public LogEvent rewrite(final LogEvent rewrite) {
        final Throwable thrown = rewrite.getThrown();
        if (thrown != null) {
            deobfuscateThrowable(thrown);
            return new Log4jLogEvent.Builder(rewrite).setThrownProxy(null).build();
        }
        return rewrite;
    }
    
    private static void deobfuscateThrowable(final Throwable thrown) {
        try {
            StacktraceDeobfuscatingRewritePolicy.DEOBFUSCATE_THROWABLE.invoke(thrown);
        }
        catch (final Error e) {
            throw e;
        }
        catch (final Throwable e2) {
            throw new RuntimeException(e2);
        }
    }
    
    @PluginFactory
    public static StacktraceDeobfuscatingRewritePolicy createPolicy() {
        return new StacktraceDeobfuscatingRewritePolicy();
    }
    
    static {
        try {
            final Class<?> cls = Class.forName("io.papermc.paper.util.StacktraceDeobfuscator");
            final MethodHandles.Lookup lookup = MethodHandles.lookup();
            final VarHandle instanceHandle = lookup.findStaticVarHandle(cls, "INSTANCE", cls);
            final Object deobfuscator = instanceHandle.get();
            DEOBFUSCATE_THROWABLE = lookup.unreflect(cls.getDeclaredMethod("deobfuscateThrowable", Throwable.class)).bindTo(deobfuscator);
        }
        catch (final ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
