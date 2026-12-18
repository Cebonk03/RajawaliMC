// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender;

import java.io.IOException;
import org.apache.logging.log4j.util.PropertiesUtil;
import java.nio.charset.Charset;
import org.apache.logging.log4j.Logger;
import java.io.FileOutputStream;
import java.io.FileDescriptor;
import org.apache.logging.log4j.core.util.CloseShieldOutputStream;
import java.io.OutputStream;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.util.Booleans;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.Filter;
import java.io.Serializable;
import org.apache.logging.log4j.core.Layout;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "Console", category = "Core", elementType = "appender", printObject = true)
public final class ConsoleAppender extends AbstractOutputStreamAppender<OutputStreamManager>
{
    public static final String PLUGIN_NAME = "Console";
    private static final ConsoleManagerFactory factory;
    private static final Target DEFAULT_TARGET;
    private static final AtomicInteger COUNT;
    private final Target target;
    
    private ConsoleAppender(final String name, final Layout<? extends Serializable> layout, final Filter filter, final OutputStreamManager manager, final boolean ignoreExceptions, final Target target, final Property[] properties) {
        super(name, layout, filter, ignoreExceptions, true, properties, manager);
        this.target = target;
    }
    
    @Deprecated
    public static ConsoleAppender createAppender(final Layout<? extends Serializable> layout, final Filter filter, final String target, final String name, final String follow, final String ignoreExceptions) {
        return ((ConsoleAppender.Builder)((ConsoleAppender.Builder)((ConsoleAppender.Builder)((ConsoleAppender.Builder)newBuilder().setLayout((Layout)layout)).setFilter(filter)).setTarget((target == null) ? ConsoleAppender.DEFAULT_TARGET : Target.valueOf(target)).setName(name)).setFollow(Boolean.parseBoolean(follow)).setIgnoreExceptions(Booleans.parseBoolean(ignoreExceptions, true))).build();
    }
    
    @Deprecated
    public static ConsoleAppender createAppender(final Layout<? extends Serializable> layout, final Filter filter, final Target target, final String name, final boolean follow, final boolean direct, final boolean ignoreExceptions) {
        return ((ConsoleAppender.Builder)((ConsoleAppender.Builder)((ConsoleAppender.Builder)((ConsoleAppender.Builder)newBuilder().setLayout((Layout)layout)).setFilter(filter)).setTarget((target == null) ? ConsoleAppender.DEFAULT_TARGET : target).setName(name)).setFollow(follow).setDirect(direct).setIgnoreExceptions(ignoreExceptions)).build();
    }
    
    public static ConsoleAppender createDefaultAppenderForLayout(final Layout<? extends Serializable> layout) {
        return new ConsoleAppender("DefaultConsole-" + ConsoleAppender.COUNT.incrementAndGet(), layout, null, getDefaultManager(layout), true, ConsoleAppender.DEFAULT_TARGET, null);
    }
    
    @PluginBuilderFactory
    public static <B extends ConsoleAppender.Builder<B>> B newBuilder() {
        return (B)new ConsoleAppender.Builder().asBuilder();
    }
    
    private static OutputStreamManager getDefaultManager(final Layout<? extends Serializable> layout) {
        final OutputStream os = getDefaultOutputStream(ConsoleAppender.DEFAULT_TARGET);
        final String managerName = ConsoleAppender.DEFAULT_TARGET.name() + ".false.false-" + ConsoleAppender.COUNT.get();
        return OutputStreamManager.getManager(managerName, new FactoryData(os, managerName, layout), ConsoleAppender.factory);
    }
    
    private static OutputStream getDefaultOutputStream(final Target target) {
        return new CloseShieldOutputStream((target == Target.SYSTEM_OUT) ? System.out : System.err);
    }
    
    private static OutputStream getDirectOutputStream(final Target target) {
        return new CloseShieldOutputStream(new FileOutputStream((target == Target.SYSTEM_OUT) ? FileDescriptor.out : FileDescriptor.err));
    }
    
    private static OutputStream getFollowOutputStream(final Target target) {
        return (target == Target.SYSTEM_OUT) ? new SystemOutStream() : new SystemErrStream();
    }
    
    public Target getTarget() {
        return this.target;
    }
    
    static {
        factory = new ConsoleManagerFactory(null);
        DEFAULT_TARGET = Target.SYSTEM_OUT;
        COUNT = new AtomicInteger();
    }
    
    public enum Target
    {
        SYSTEM_OUT {
            @Override
            public Charset getDefaultCharset() {
                return this.getCharset("sun.stdout.encoding", Charset.defaultCharset());
            }
        }, 
        SYSTEM_ERR {
            @Override
            public Charset getDefaultCharset() {
                return this.getCharset("sun.stderr.encoding", Charset.defaultCharset());
            }
        };
        
        public abstract Charset getDefaultCharset();
        
        protected Charset getCharset(final String property, final Charset defaultCharset) {
            return new PropertiesUtil(PropertiesUtil.getSystemProperties()).getCharsetProperty(property, defaultCharset);
        }
    }
    
    private static class SystemErrStream extends OutputStream
    {
        public SystemErrStream() {
        }
        
        @Override
        public void close() {
        }
        
        @Override
        public void flush() {
            System.err.flush();
        }
        
        @Override
        public void write(final byte[] b) throws IOException {
            System.err.write(b);
        }
        
        @Override
        public void write(final byte[] b, final int off, final int len) throws IOException {
            System.err.write(b, off, len);
        }
        
        @Override
        public void write(final int b) {
            System.err.write(b);
        }
    }
    
    private static class SystemOutStream extends OutputStream
    {
        public SystemOutStream() {
        }
        
        @Override
        public void close() {
        }
        
        @Override
        public void flush() {
            System.out.flush();
        }
        
        @Override
        public void write(final byte[] b) throws IOException {
            System.out.write(b);
        }
        
        @Override
        public void write(final byte[] b, final int off, final int len) throws IOException {
            System.out.write(b, off, len);
        }
        
        @Override
        public void write(final int b) throws IOException {
            System.out.write(b);
        }
    }
    
    private static class FactoryData
    {
        private final OutputStream os;
        private final String name;
        private final Layout<? extends Serializable> layout;
        
        public FactoryData(final OutputStream os, final String type, final Layout<? extends Serializable> layout) {
            this.os = os;
            this.name = type;
            this.layout = layout;
        }
    }
    
    private static class ConsoleManagerFactory implements ManagerFactory<OutputStreamManager, FactoryData>
    {
        @Override
        public OutputStreamManager createManager(final String name, final FactoryData data) {
            return new OutputStreamManager(data.os, data.name, data.layout, true);
        }
    }
}
