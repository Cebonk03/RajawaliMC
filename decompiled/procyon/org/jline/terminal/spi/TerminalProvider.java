// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.terminal.spi;

import java.util.Properties;
import org.jline.terminal.Size;
import org.jline.terminal.Attributes;
import java.io.OutputStream;
import java.io.InputStream;
import java.io.IOException;
import org.jline.terminal.Terminal;
import java.nio.charset.Charset;

public interface TerminalProvider
{
    String name();
    
    Terminal sysTerminal(final String p0, final String p1, final boolean p2, final Charset p3, final boolean p4, final Terminal.SignalHandler p5, final boolean p6, final SystemStream p7) throws IOException;
    
    Terminal newTerminal(final String p0, final String p1, final InputStream p2, final OutputStream p3, final Charset p4, final Terminal.SignalHandler p5, final boolean p6, final Attributes p7, final Size p8) throws IOException;
    
    boolean isSystemStream(final SystemStream p0);
    
    String systemStreamName(final SystemStream p0);
    
    int systemStreamWidth(final SystemStream p0);
    
    default TerminalProvider load(final String name) throws IOException {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null) {
            cl = ClassLoader.getSystemClassLoader();
        }
        final InputStream is = cl.getResourceAsStream("META-INF/services/org/jline/terminal/provider/" + name);
        if (is != null) {
            final Properties props = new Properties();
            try {
                props.load(is);
                final String className = props.getProperty("class");
                if (className == null) {
                    throw new IOException("No class defined in terminal provider file " + name);
                }
                final Class<?> clazz = cl.loadClass(className);
                return (TerminalProvider)clazz.getConstructor((Class<?>[])new Class[0]).newInstance(new Object[0]);
            }
            catch (final Exception e) {
                throw new IOException("Unable to load terminal provider " + name + ": " + e.getMessage(), e);
            }
        }
        throw new IOException("Unable to find terminal provider " + name);
    }
}
