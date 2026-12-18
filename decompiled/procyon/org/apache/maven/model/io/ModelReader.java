// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.io;

import java.io.InputStream;
import java.io.Reader;
import java.io.IOException;
import org.apache.maven.model.Model;
import java.util.Map;
import java.io.File;

public interface ModelReader
{
    public static final String IS_STRICT = "org.apache.maven.model.io.isStrict";
    public static final String INPUT_SOURCE = "org.apache.maven.model.io.inputSource";
    
    Model read(final File p0, final Map<String, ?> p1) throws IOException, ModelParseException;
    
    Model read(final Reader p0, final Map<String, ?> p1) throws IOException, ModelParseException;
    
    Model read(final InputStream p0, final Map<String, ?> p1) throws IOException, ModelParseException;
}
