// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.locator;

import java.io.File;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultModelLocator implements ModelLocator
{
    @Override
    public File locatePom(final File projectDirectory) {
        return new File(projectDirectory, "pom.xml");
    }
}
