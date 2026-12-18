// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.building;

import java.io.IOException;
import java.io.InputStream;

public interface Source
{
    InputStream getInputStream() throws IOException;
    
    String getLocation();
}
