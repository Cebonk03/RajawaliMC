// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.config;

import java.io.Serializable;
import java.util.Collections;
import java.util.Map;
import org.apache.logging.log4j.core.layout.ByteBufferDestination;
import java.nio.charset.Charset;
import org.apache.logging.log4j.status.StatusData;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.StringLayout;

final class DefaultLayout implements StringLayout
{
    static final StringLayout INSTANCE;
    
    private DefaultLayout() {
    }
    
    @Override
    public String toSerializable(final LogEvent event) {
        return new StatusData(event.getSource(), event.getLevel(), event.getMessage(), event.getThrown(), event.getThreadName()).getFormattedStatus() + System.lineSeparator();
    }
    
    @Override
    public byte[] toByteArray(final LogEvent event) {
        return this.toSerializable(event).getBytes(Charset.defaultCharset());
    }
    
    @Override
    public void encode(final LogEvent event, final ByteBufferDestination destination) {
        final byte[] data = this.toByteArray(event);
        destination.writeBytes(data, 0, data.length);
    }
    
    @Override
    public String getContentType() {
        return "text/plain";
    }
    
    @Override
    public Charset getCharset() {
        return Charset.defaultCharset();
    }
    
    @Override
    public byte[] getFooter() {
        return null;
    }
    
    @Override
    public byte[] getHeader() {
        return null;
    }
    
    @Override
    public Map<String, String> getContentFormat() {
        return Collections.emptyMap();
    }
    
    static {
        INSTANCE = new DefaultLayout();
    }
}
