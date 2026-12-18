// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.repository.internal;

import org.apache.maven.model.DistributionManagement;
import java.util.HashMap;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.ArtifactType;
import java.util.Collection;
import org.eclipse.aether.graph.Exclusion;
import java.util.ArrayList;
import org.eclipse.aether.artifact.DefaultArtifact;
import java.util.Collections;
import org.eclipse.aether.artifact.DefaultArtifactType;
import java.util.List;
import org.apache.maven.model.Prerequisites;
import org.apache.maven.model.DependencyManagement;
import java.util.Iterator;
import org.eclipse.aether.artifact.ArtifactTypeRegistry;
import java.util.Map;
import org.apache.maven.model.License;
import java.util.LinkedHashMap;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.Repository;
import org.apache.maven.model.Model;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;
import org.eclipse.aether.RepositorySystemSession;

public class ArtifactDescriptorReaderDelegate
{
    public void populateResult(final RepositorySystemSession session, final ArtifactDescriptorResult result, final Model model) {
        final ArtifactTypeRegistry stereotypes = session.getArtifactTypeRegistry();
        for (final Repository r : model.getRepositories()) {
            result.addRepository(ArtifactDescriptorUtils.toRemoteRepository(r));
        }
        for (final Dependency dependency : model.getDependencies()) {
            result.addDependency(this.convert(dependency, stereotypes));
        }
        final DependencyManagement mgmt = model.getDependencyManagement();
        if (mgmt != null) {
            for (final Dependency dependency2 : mgmt.getDependencies()) {
                result.addManagedDependency(this.convert(dependency2, stereotypes));
            }
        }
        final Map<String, Object> properties = new LinkedHashMap<String, Object>();
        final Prerequisites prerequisites = model.getPrerequisites();
        if (prerequisites != null) {
            properties.put("prerequisites.maven", prerequisites.getMaven());
        }
        final List<License> licenses = model.getLicenses();
        properties.put("license.count", licenses.size());
        for (int i = 0; i < licenses.size(); ++i) {
            final License license = licenses.get(i);
            properties.put("license." + i + ".name", license.getName());
            properties.put("license." + i + ".url", license.getUrl());
            properties.put("license." + i + ".comments", license.getComments());
            properties.put("license." + i + ".distribution", license.getDistribution());
        }
        result.setProperties((Map)properties);
        this.setArtifactProperties(result, model);
    }
    
    private org.eclipse.aether.graph.Dependency convert(final Dependency dependency, final ArtifactTypeRegistry stereotypes) {
        ArtifactType stereotype = stereotypes.get(dependency.getType());
        if (stereotype == null) {
            stereotype = new DefaultArtifactType(dependency.getType());
        }
        final boolean system = dependency.getSystemPath() != null && !dependency.getSystemPath().isEmpty();
        Map<String, String> props = null;
        if (system) {
            props = Collections.singletonMap("localPath", dependency.getSystemPath());
        }
        final Artifact artifact = (Artifact)new DefaultArtifact(dependency.getGroupId(), dependency.getArtifactId(), dependency.getClassifier(), (String)null, dependency.getVersion(), (Map)props, stereotype);
        final List<Exclusion> exclusions = new ArrayList<Exclusion>(dependency.getExclusions().size());
        for (final org.apache.maven.model.Exclusion exclusion : dependency.getExclusions()) {
            exclusions.add(this.convert(exclusion));
        }
        final org.eclipse.aether.graph.Dependency result = new org.eclipse.aether.graph.Dependency(artifact, dependency.getScope(), (dependency.getOptional() != null) ? Boolean.valueOf(dependency.isOptional()) : null, (Collection)exclusions);
        return result;
    }
    
    private Exclusion convert(final org.apache.maven.model.Exclusion exclusion) {
        return new Exclusion(exclusion.getGroupId(), exclusion.getArtifactId(), "*", "*");
    }
    
    private void setArtifactProperties(final ArtifactDescriptorResult result, final Model model) {
        String downloadUrl = null;
        final DistributionManagement distMgmt = model.getDistributionManagement();
        if (distMgmt != null) {
            downloadUrl = distMgmt.getDownloadUrl();
        }
        if (downloadUrl != null && !downloadUrl.isEmpty()) {
            final Artifact artifact = result.getArtifact();
            final Map<String, String> props = new HashMap<String, String>(artifact.getProperties());
            props.put("downloadUrl", downloadUrl);
            result.setArtifact(artifact.setProperties(props));
        }
    }
}
