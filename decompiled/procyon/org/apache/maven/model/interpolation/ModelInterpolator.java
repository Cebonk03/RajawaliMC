// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.interpolation;

import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import java.io.File;
import org.apache.maven.model.Model;

public interface ModelInterpolator
{
    Model interpolateModel(final Model p0, final File p1, final ModelBuildingRequest p2, final ModelProblemCollector p3);
}
