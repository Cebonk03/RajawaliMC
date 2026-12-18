// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.composition;

import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.DependencyManagement;
import java.util.List;
import org.apache.maven.model.Model;

public interface DependencyManagementImporter
{
    void importManagement(final Model p0, final List<? extends DependencyManagement> p1, final ModelBuildingRequest p2, final ModelProblemCollector p3);
}
