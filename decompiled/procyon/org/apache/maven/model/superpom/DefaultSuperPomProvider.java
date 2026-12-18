// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.superpom;

import java.io.InputStream;
import java.io.IOException;
import java.util.Map;
import org.apache.maven.model.InputSource;
import java.util.HashMap;
import javax.inject.Inject;
import org.apache.maven.model.building.ModelProcessor;
import org.apache.maven.model.Model;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultSuperPomProvider implements SuperPomProvider
{
    private Model superModel;
    @Inject
    private ModelProcessor modelProcessor;
    
    public DefaultSuperPomProvider setModelProcessor(final ModelProcessor modelProcessor) {
        this.modelProcessor = modelProcessor;
        return this;
    }
    
    @Override
    public Model getSuperModel(final String version) {
        if (this.superModel == null) {
            final String resource = "/org/apache/maven/model/pom-" + version + ".xml";
            final InputStream is = this.getClass().getResourceAsStream(resource);
            if (is == null) {
                throw new IllegalStateException("The super POM " + resource + " was not found, please verify the integrity of your Maven installation");
            }
            try {
                final Map<String, Object> options = new HashMap<String, Object>();
                options.put("xml:4.0.0", "xml:4.0.0");
                final String modelId = "org.apache.maven:maven-model-builder:" + this.getClass().getPackage().getImplementationVersion() + ":super-pom";
                final InputSource inputSource = new InputSource();
                inputSource.setModelId(modelId);
                inputSource.setLocation(this.getClass().getResource(resource).toExternalForm());
                options.put("org.apache.maven.model.io.inputSource", inputSource);
                this.superModel = this.modelProcessor.read(is, options);
            }
            catch (final IOException e) {
                throw new IllegalStateException("The super POM " + resource + " is damaged, please verify the integrity of your Maven installation", e);
            }
        }
        return this.superModel;
    }
}
