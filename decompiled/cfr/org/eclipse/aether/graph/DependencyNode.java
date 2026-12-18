/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.graph;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.DependencyVisitor;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.version.Version;
import org.eclipse.aether.version.VersionConstraint;

public interface DependencyNode {
    public static final int MANAGED_VERSION = 1;
    public static final int MANAGED_SCOPE = 2;
    public static final int MANAGED_OPTIONAL = 4;
    public static final int MANAGED_PROPERTIES = 8;
    public static final int MANAGED_EXCLUSIONS = 16;

    public List<DependencyNode> getChildren();

    public void setChildren(List<DependencyNode> var1);

    public Dependency getDependency();

    public Artifact getArtifact();

    public void setArtifact(Artifact var1);

    public List<? extends Artifact> getRelocations();

    public Collection<? extends Artifact> getAliases();

    public VersionConstraint getVersionConstraint();

    public Version getVersion();

    public void setScope(String var1);

    public void setOptional(Boolean var1);

    public int getManagedBits();

    public List<RemoteRepository> getRepositories();

    public String getRequestContext();

    public void setRequestContext(String var1);

    public Map<?, ?> getData();

    public void setData(Map<Object, Object> var1);

    public void setData(Object var1, Object var2);

    public boolean accept(DependencyVisitor var1);
}

