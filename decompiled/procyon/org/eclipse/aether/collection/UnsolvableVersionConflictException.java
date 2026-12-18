// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.collection;

import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.version.VersionConstraint;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Collections;
import org.eclipse.aether.graph.DependencyNode;
import java.util.List;
import java.util.Collection;
import org.eclipse.aether.RepositoryException;

public class UnsolvableVersionConflictException extends RepositoryException
{
    private final transient Collection<String> versions;
    private final transient Collection<? extends List<? extends DependencyNode>> paths;
    
    public UnsolvableVersionConflictException(final Collection<? extends List<? extends DependencyNode>> paths) {
        super("Could not resolve version conflict among " + toPaths(paths));
        if (paths == null) {
            this.paths = (Collection<? extends List<? extends DependencyNode>>)Collections.emptyList();
            this.versions = (Collection<String>)Collections.emptyList();
        }
        else {
            this.paths = paths;
            this.versions = new LinkedHashSet<String>();
            for (final List<? extends DependencyNode> path : paths) {
                final VersionConstraint constraint = ((DependencyNode)path.get(path.size() - 1)).getVersionConstraint();
                if (constraint != null && constraint.getRange() != null) {
                    this.versions.add(constraint.toString());
                }
            }
        }
    }
    
    private static String toPaths(final Collection<? extends List<? extends DependencyNode>> paths) {
        String result = "";
        if (paths != null) {
            final Collection<String> strings = new LinkedHashSet<String>();
            for (final List<? extends DependencyNode> path : paths) {
                strings.add(toPath(path));
            }
            result = strings.toString();
        }
        return result;
    }
    
    private static String toPath(final List<? extends DependencyNode> path) {
        final StringBuilder buffer = new StringBuilder(256);
        final Iterator<? extends DependencyNode> it = path.iterator();
        while (it.hasNext()) {
            final DependencyNode node = (DependencyNode)it.next();
            if (node.getDependency() == null) {
                continue;
            }
            final Artifact artifact = node.getDependency().getArtifact();
            buffer.append(artifact.getGroupId());
            buffer.append(':').append(artifact.getArtifactId());
            buffer.append(':').append(artifact.getExtension());
            if (artifact.getClassifier().length() > 0) {
                buffer.append(':').append(artifact.getClassifier());
            }
            buffer.append(':').append(node.getVersionConstraint());
            if (!it.hasNext()) {
                continue;
            }
            buffer.append(" -> ");
        }
        return buffer.toString();
    }
    
    public Collection<? extends List<? extends DependencyNode>> getPaths() {
        return this.paths;
    }
    
    public Collection<String> getVersions() {
        return this.versions;
    }
}
