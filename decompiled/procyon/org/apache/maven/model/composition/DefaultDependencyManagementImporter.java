// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.composition;

import java.util.Iterator;
import java.util.Map;
import java.util.Collection;
import java.util.ArrayList;
import org.apache.maven.model.Dependency;
import java.util.LinkedHashMap;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.DependencyManagement;
import java.util.List;
import org.apache.maven.model.Model;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultDependencyManagementImporter implements DependencyManagementImporter
{
    @Override
    public void importManagement(final Model target, final List<? extends DependencyManagement> sources, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        if (sources != null && !sources.isEmpty()) {
            final Map<String, Dependency> dependencies = new LinkedHashMap<String, Dependency>();
            DependencyManagement depMgmt = target.getDependencyManagement();
            if (depMgmt != null) {
                for (final Dependency dependency : depMgmt.getDependencies()) {
                    dependencies.put(dependency.getManagementKey(), dependency);
                }
            }
            else {
                depMgmt = new DependencyManagement();
                target.setDependencyManagement(depMgmt);
            }
            for (final DependencyManagement source : sources) {
                for (final Dependency dependency2 : source.getDependencies()) {
                    final String key = dependency2.getManagementKey();
                    if (!dependencies.containsKey(key)) {
                        dependencies.put(key, dependency2);
                    }
                }
            }
            depMgmt.setDependencies((List)new ArrayList(dependencies.values()));
        }
    }
}
