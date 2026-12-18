// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.plugin;

import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;

public interface ReportConfigurationExpander
{
    void expandPluginConfiguration(final Model p0, final ModelBuildingRequest p1, final ModelProblemCollector p2);
}
