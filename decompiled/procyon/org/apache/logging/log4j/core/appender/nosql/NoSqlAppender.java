// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender.nosql;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.appender.db.AbstractDatabaseManager;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.config.Property;
import java.io.Serializable;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.util.KeyValuePair;
import org.apache.logging.log4j.core.util.Booleans;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.appender.db.AbstractDatabaseAppender;

@Plugin(name = "NoSql", category = "Core", elementType = "appender", printObject = true)
public final class NoSqlAppender extends AbstractDatabaseAppender<NoSqlDatabaseManager<?>>
{
    private final String description;
    
    @Deprecated
    public static NoSqlAppender createAppender(final String name, final String ignore, final Filter filter, final String bufferSize, final NoSqlProvider<?> provider) {
        if (provider == null) {
            NoSqlAppender.LOGGER.error("NoSQL provider not specified for appender [{}].", name);
            return null;
        }
        final int bufferSizeInt = AbstractAppender.parseInt(bufferSize, 0);
        final boolean ignoreExceptions = Booleans.parseBoolean(ignore, true);
        final String managerName = "noSqlManager{ description=" + name + ", bufferSize=" + bufferSizeInt + ", provider=" + provider + " }";
        final NoSqlDatabaseManager<?> manager = (NoSqlDatabaseManager<?>)NoSqlDatabaseManager.getNoSqlDatabaseManager(managerName, bufferSizeInt, (NoSqlProvider)provider, (KeyValuePair[])null, (Configuration)null);
        if (manager == null) {
            return null;
        }
        return new NoSqlAppender(name, filter, null, ignoreExceptions, null, manager);
    }
    
    @PluginBuilderFactory
    public static <B extends NoSqlAppender.Builder<B>> B newBuilder() {
        return (B)new NoSqlAppender.Builder().asBuilder();
    }
    
    private NoSqlAppender(final String name, final Filter filter, final Layout<? extends Serializable> layout, final boolean ignoreExceptions, final Property[] properties, final NoSqlDatabaseManager<?> manager) {
        super(name, filter, layout, ignoreExceptions, properties, (AbstractDatabaseManager)manager);
        this.description = this.getName() + "{ manager=" + ((AbstractDatabaseAppender<Object>)this).getManager() + " }";
    }
    
    @Override
    public String toString() {
        return this.description;
    }
}
