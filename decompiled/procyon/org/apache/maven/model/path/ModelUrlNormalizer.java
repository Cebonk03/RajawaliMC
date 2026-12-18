// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.path;

import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;

public interface ModelUrlNormalizer
{
    void normalize(final Model p0, final ModelBuildingRequest p1);
}
