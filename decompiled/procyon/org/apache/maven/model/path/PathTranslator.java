// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.path;

import java.io.File;

public interface PathTranslator
{
    String alignToBaseDirectory(final String p0, final File p1);
}
