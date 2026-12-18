// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.selector;

import java.util.Iterator;
import java.util.Arrays;
import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.artifact.Artifact;
import java.util.Objects;
import org.eclipse.aether.graph.Dependency;
import java.util.Comparator;
import java.util.TreeSet;
import java.util.Collection;
import org.eclipse.aether.graph.Exclusion;
import org.eclipse.aether.collection.DependencySelector;

public final class ExclusionDependencySelector implements DependencySelector
{
    private final Exclusion[] exclusions;
    private int hashCode;
    
    public ExclusionDependencySelector() {
        this.exclusions = new Exclusion[0];
    }
    
    public ExclusionDependencySelector(final Collection<Exclusion> exclusions) {
        if (exclusions != null && !exclusions.isEmpty()) {
            final TreeSet<Exclusion> sorted = new TreeSet<Exclusion>((Comparator<? super Exclusion>)ExclusionDependencySelector.ExclusionComparator.INSTANCE);
            sorted.addAll(exclusions);
            this.exclusions = sorted.toArray(new Exclusion[0]);
        }
        else {
            this.exclusions = new Exclusion[0];
        }
    }
    
    private ExclusionDependencySelector(final Exclusion[] exclusions) {
        this.exclusions = exclusions;
    }
    
    @Override
    public boolean selectDependency(final Dependency dependency) {
        Objects.requireNonNull(dependency, "dependency cannot be null");
        final Artifact artifact = dependency.getArtifact();
        for (final Exclusion exclusion : this.exclusions) {
            if (this.matches(exclusion, artifact)) {
                return false;
            }
        }
        return true;
    }
    
    private boolean matches(final Exclusion exclusion, final Artifact artifact) {
        return this.matches(exclusion.getArtifactId(), artifact.getArtifactId()) && this.matches(exclusion.getGroupId(), artifact.getGroupId()) && this.matches(exclusion.getExtension(), artifact.getExtension()) && this.matches(exclusion.getClassifier(), artifact.getClassifier());
    }
    
    private boolean matches(final String pattern, final String value) {
        return "*".equals(pattern) || pattern.equals(value);
    }
    
    @Override
    public DependencySelector deriveChildSelector(final DependencyCollectionContext context) {
        Objects.requireNonNull(context, "context cannot be null");
        final Dependency dependency = context.getDependency();
        final Collection<Exclusion> exclusions = (dependency != null) ? dependency.getExclusions() : null;
        if (exclusions == null || exclusions.isEmpty()) {
            return this;
        }
        Exclusion[] merged = this.exclusions;
        int count = merged.length;
        for (final Exclusion exclusion : exclusions) {
            int index = Arrays.binarySearch(merged, exclusion, (Comparator<? super Exclusion>)ExclusionDependencySelector.ExclusionComparator.INSTANCE);
            if (index < 0) {
                index = -(index + 1);
                if (count >= merged.length) {
                    final Exclusion[] tmp = new Exclusion[merged.length + exclusions.size()];
                    System.arraycopy(merged, 0, tmp, 0, index);
                    tmp[index] = exclusion;
                    System.arraycopy(merged, index, tmp, index + 1, count - index);
                    merged = tmp;
                }
                else {
                    System.arraycopy(merged, index, merged, index + 1, count - index);
                    merged[index] = exclusion;
                }
                ++count;
            }
        }
        if (merged == this.exclusions) {
            return this;
        }
        if (merged.length != count) {
            final Exclusion[] tmp2 = new Exclusion[count];
            System.arraycopy(merged, 0, tmp2, 0, count);
            merged = tmp2;
        }
        return new ExclusionDependencySelector(merged);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (null == obj || !this.getClass().equals(obj.getClass())) {
            return false;
        }
        final ExclusionDependencySelector that = (ExclusionDependencySelector)obj;
        return Arrays.equals(this.exclusions, that.exclusions);
    }
    
    @Override
    public int hashCode() {
        if (this.hashCode == 0) {
            int hash = this.getClass().hashCode();
            hash = hash * 31 + Arrays.hashCode(this.exclusions);
            this.hashCode = hash;
        }
        return this.hashCode;
    }
    
    @Override
    public String toString() {
        final StringBuilder builder = new StringBuilder().append(this.getClass().getSimpleName()).append('(');
        for (int i = 0; i < this.exclusions.length; ++i) {
            builder.append(this.exclusions[i]);
            if (i < this.exclusions.length - 1) {
                builder.append(", ");
            }
        }
        return builder.append(')').toString();
    }
}
