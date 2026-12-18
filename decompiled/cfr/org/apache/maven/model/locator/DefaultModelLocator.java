/*
 * Decompiled with CFR 0.152.
 */
package org.apache.maven.model.locator;

import java.io.File;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.model.locator.ModelLocator;

@Named
@Singleton
public class DefaultModelLocator
implements ModelLocator {
    private static transient /* synthetic */ String ssgTsnYhnp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public File locatePom(File projectDirectory) {
        return new File(projectDirectory, "pom.xml");
    }
}

