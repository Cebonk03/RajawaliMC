// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.building;

import org.apache.maven.model.io.ModelReader;
import org.apache.maven.model.locator.ModelLocator;

public interface ModelProcessor extends ModelLocator, ModelReader
{
    public static final String SOURCE = "org.apache.maven.model.building.source";
}
