/*
 * Decompiled with CFR 0.152.
 */
package org.apache.maven.model.path;

import java.io.File;
import javax.inject.Named;
import javax.inject.Singleton;
import org.apache.maven.model.path.PathTranslator;

@Named
@Singleton
public class DefaultPathTranslator
implements PathTranslator {
    private static transient /* synthetic */ String CvDklIrhZd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public String alignToBaseDirectory(String path, File basedir) {
        String result = path;
        if (path != null && basedir != null) {
            File file = new File(path = path.replace('\\', File.separatorChar).replace('/', File.separatorChar));
            result = file.isAbsolute() ? file.getPath() : (file.getPath().startsWith(File.separator) ? file.getAbsolutePath() : new File(new File(basedir, path).toURI().normalize()).getAbsolutePath());
        }
        return result;
    }
}

