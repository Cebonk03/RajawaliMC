// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.inheritance;

import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;

public interface InheritanceAssembler
{
    void assembleModelInheritance(final Model p0, final Model p1, final ModelBuildingRequest p2, final ModelProblemCollector p3);
}
