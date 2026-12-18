// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.io;

import org.codehaus.plexus.util.xml.pull.XmlPullParserException;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.apache.maven.model.io.xpp3.MavenXpp3ReaderEx;
import org.apache.maven.model.InputSource;
import org.codehaus.plexus.util.xml.XmlStreamReader;
import org.codehaus.plexus.util.ReaderFactory;
import java.io.Reader;
import java.io.IOException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.util.Objects;
import org.apache.maven.model.Model;
import java.util.Map;
import java.io.File;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultModelReader implements ModelReader
{
    @Override
    public Model read(final File input, final Map<String, ?> options) throws IOException {
        Objects.requireNonNull(input, "input cannot be null");
        final Model model = this.read(new FileInputStream(input), options);
        model.setPomFile(input);
        return model;
    }
    
    @Override
    public Model read(final Reader input, final Map<String, ?> options) throws IOException {
        Objects.requireNonNull(input, "input cannot be null");
        try (final Reader in = input) {
            return this.read(in, this.isStrict(options), this.getSource(options));
        }
    }
    
    @Override
    public Model read(final InputStream input, final Map<String, ?> options) throws IOException {
        Objects.requireNonNull(input, "input cannot be null");
        try (final XmlStreamReader in = ReaderFactory.newXmlReader(input)) {
            return this.read(in, this.isStrict(options), this.getSource(options));
        }
    }
    
    private boolean isStrict(final Map<String, ?> options) {
        final Object value = (options != null) ? options.get("org.apache.maven.model.io.isStrict") : null;
        return value == null || Boolean.parseBoolean(value.toString());
    }
    
    private InputSource getSource(final Map<String, ?> options) {
        final Object value = (options != null) ? options.get("org.apache.maven.model.io.inputSource") : null;
        return (InputSource)value;
    }
    
    private Model read(final Reader reader, final boolean strict, final InputSource source) throws IOException {
        try {
            if (source != null) {
                return new MavenXpp3ReaderEx().read(reader, strict, source);
            }
            return new MavenXpp3Reader().read(reader, strict);
        }
        catch (final XmlPullParserException e) {
            throw new ModelParseException(e.getMessage(), e.getLineNumber(), e.getColumnNumber(), e);
        }
    }
}
