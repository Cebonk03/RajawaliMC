// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.util.EnglishEnums;
import org.apache.logging.log4j.core.net.Protocol;
import org.apache.logging.log4j.core.layout.LoggerFields;
import java.nio.charset.Charset;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.net.Facility;
import org.apache.logging.log4j.core.net.ssl.SslConfiguration;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.net.Advertiser;
import org.apache.logging.log4j.core.net.AbstractSocketManager;
import org.apache.logging.log4j.core.Filter;
import java.io.Serializable;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "Syslog", category = "Core", elementType = "appender", printObject = true)
public class SyslogAppender extends SocketAppender
{
    protected static final String RFC5424 = "RFC5424";
    
    protected SyslogAppender(final String name, final Layout<? extends Serializable> layout, final Filter filter, final boolean ignoreExceptions, final boolean immediateFlush, final AbstractSocketManager manager, final Advertiser advertiser, final Property[] properties) {
        super(name, layout, filter, manager, ignoreExceptions, immediateFlush, advertiser, properties);
    }
    
    @Deprecated
    protected SyslogAppender(final String name, final Layout<? extends Serializable> layout, final Filter filter, final boolean ignoreExceptions, final boolean immediateFlush, final AbstractSocketManager manager, final Advertiser advertiser) {
        super(name, layout, filter, manager, ignoreExceptions, immediateFlush, advertiser, Property.EMPTY_ARRAY);
    }
    
    @Deprecated
    public static <B extends SyslogAppender.Builder<B>> SyslogAppender createAppender(final String host, final int port, final String protocolStr, final SslConfiguration sslConfiguration, final int connectTimeoutMillis, final int reconnectDelayMillis, final boolean immediateFail, final String name, final boolean immediateFlush, final boolean ignoreExceptions, final Facility facility, final String id, final int enterpriseNumber, final boolean includeMdc, final String mdcId, final String mdcPrefix, final String eventPrefix, final boolean newLine, final String escapeNL, final String appName, final String msgId, final String excludes, final String includes, final String required, final String format, final Filter filter, final Configuration configuration, final Charset charset, final String exceptionPattern, final LoggerFields[] loggerFields, final boolean advertise) {
        return ((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)((SyslogAppender.Builder)newSyslogAppenderBuilder().setHost(host)).setPort(port)).setProtocol((Protocol)EnglishEnums.valueOf(Protocol.class, protocolStr))).setSslConfiguration(sslConfiguration)).setConnectTimeoutMillis(connectTimeoutMillis)).setReconnectDelayMillis(reconnectDelayMillis)).setImmediateFail(immediateFail)).setName(appName)).setImmediateFlush(immediateFlush)).setIgnoreExceptions(ignoreExceptions)).setFilter(filter)).setConfiguration(configuration)).setAdvertise(advertise)).setFacility(facility).setId(id).setEnterpriseNumber(enterpriseNumber).setIncludeMdc(includeMdc).setMdcId(mdcId).setMdcPrefix(mdcPrefix).setEventPrefix(eventPrefix).setNewLine(newLine).setAppName(appName).setMsgId(msgId).setExcludes(excludes).setIncludeMdc(includeMdc).setRequired(required).setFormat(format).setCharsetName(charset).setExceptionPattern(exceptionPattern).setLoggerFields(loggerFields).build();
    }
    
    @PluginBuilderFactory
    public static <B extends SyslogAppender.Builder<B>> B newSyslogAppenderBuilder() {
        return (B)new SyslogAppender.Builder().asBuilder();
    }
}
