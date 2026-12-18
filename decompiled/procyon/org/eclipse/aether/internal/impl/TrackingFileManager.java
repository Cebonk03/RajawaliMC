// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import java.util.Map;
import java.util.Properties;
import java.io.File;

public interface TrackingFileManager
{
    Properties read(final File p0);
    
    Properties update(final File p0, final Map<String, String> p1);
}
