// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import org.apache.logging.log4j.status.StatusLogger;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.InputStream;
import java.util.Iterator;
import java.io.IOException;
import java.net.URL;
import java.util.Properties;
import org.apache.logging.log4j.Logger;

public class PropertyFilePropertySource extends PropertiesPropertySource
{
    private static final Logger LOGGER;
    
    public PropertyFilePropertySource(final String fileName) {
        this(fileName, true);
    }
    
    public PropertyFilePropertySource(final String fileName, final boolean useTccl) {
        super(loadPropertiesFile(fileName, useTccl));
    }
    
    @SuppressFBWarnings(value = { "URLCONNECTION_SSRF_FD" }, justification = "This property source should only be used with hardcoded file names.")
    private static Properties loadPropertiesFile(final String fileName, final boolean useTccl) {
        final Properties props = new Properties();
        for (final URL url : LoaderUtil.findResources(fileName, useTccl)) {
            try (final InputStream in = url.openStream()) {
                props.load(in);
                if (in == null) {
                    continue;
                }
            }
            catch (final IOException error) {
                PropertyFilePropertySource.LOGGER.error("Unable to read URL `{}`", url, error);
            }
        }
        return props;
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
