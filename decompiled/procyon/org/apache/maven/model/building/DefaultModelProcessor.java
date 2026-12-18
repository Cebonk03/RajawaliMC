// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.building;

import java.io.InputStream;
import java.io.Reader;
import java.io.IOException;
import org.apache.maven.model.Model;
import java.util.Map;
import java.io.File;
import org.apache.maven.model.io.ModelReader;
import javax.inject.Inject;
import org.apache.maven.model.locator.ModelLocator;
import org.eclipse.sisu.Typed;
import javax.inject.Singleton;
import javax.inject.Named;

@Named("core-default")
@Singleton
@Typed({ ModelProcessor.class })
public class DefaultModelProcessor implements ModelProcessor
{
    @Inject
    private ModelLocator locator;
    @Inject
    private ModelReader reader;
    
    public DefaultModelProcessor setModelLocator(final ModelLocator locator) {
        this.locator = locator;
        return this;
    }
    
    public DefaultModelProcessor setModelReader(final ModelReader reader) {
        this.reader = reader;
        return this;
    }
    
    @Override
    public File locatePom(final File projectDirectory) {
        return this.locator.locatePom(projectDirectory);
    }
    
    @Override
    public Model read(final File input, final Map<String, ?> options) throws IOException {
        return this.reader.read(input, options);
    }
    
    @Override
    public Model read(final Reader input, final Map<String, ?> options) throws IOException {
        return this.reader.read(input, options);
    }
    
    @Override
    public Model read(final InputStream input, final Map<String, ?> options) throws IOException {
        return this.reader.read(input, options);
    }
}
