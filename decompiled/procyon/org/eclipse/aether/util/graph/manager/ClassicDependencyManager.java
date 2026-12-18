// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.util.graph.manager;

import org.eclipse.aether.collection.DependencyManagement;
import org.eclipse.aether.artifact.Artifact;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.HashMap;
import org.eclipse.aether.graph.Dependency;
import java.util.Objects;
import org.eclipse.aether.collection.DependencyCollectionContext;
import java.util.Collections;
import org.eclipse.aether.graph.Exclusion;
import java.util.Collection;
import java.util.Map;
import org.eclipse.aether.collection.DependencyManager;

public final class ClassicDependencyManager implements DependencyManager
{
    private final int depth;
    private final Map<Object, String> managedVersions;
    private final Map<Object, String> managedScopes;
    private final Map<Object, Boolean> managedOptionals;
    private final Map<Object, String> managedLocalPaths;
    private final Map<Object, Collection<Exclusion>> managedExclusions;
    private int hashCode;
    
    public ClassicDependencyManager() {
        this(0, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
    }
    
    private ClassicDependencyManager(final int depth, final Map<Object, String> managedVersions, final Map<Object, String> managedScopes, final Map<Object, Boolean> managedOptionals, final Map<Object, String> managedLocalPaths, final Map<Object, Collection<Exclusion>> managedExclusions) {
        this.depth = depth;
        this.managedVersions = managedVersions;
        this.managedScopes = managedScopes;
        this.managedOptionals = managedOptionals;
        this.managedLocalPaths = managedLocalPaths;
        this.managedExclusions = managedExclusions;
    }
    
    @Override
    public DependencyManager deriveChildManager(final DependencyCollectionContext context) {
        Objects.requireNonNull(context, "context cannot be null");
        if (this.depth >= 2) {
            return this;
        }
        if (this.depth == 1) {
            return new ClassicDependencyManager(this.depth + 1, this.managedVersions, this.managedScopes, this.managedOptionals, this.managedLocalPaths, this.managedExclusions);
        }
        Map<Object, String> managedVersions = this.managedVersions;
        Map<Object, String> managedScopes = this.managedScopes;
        Map<Object, Boolean> managedOptionals = this.managedOptionals;
        Map<Object, String> managedLocalPaths = this.managedLocalPaths;
        Map<Object, Collection<Exclusion>> managedExclusions = this.managedExclusions;
        for (final Dependency managedDependency : context.getManagedDependencies()) {
            final Artifact artifact = managedDependency.getArtifact();
            final Object key = this.getKey(artifact);
            final String version = artifact.getVersion();
            if (version.length() > 0 && !managedVersions.containsKey(key)) {
                if (managedVersions == this.managedVersions) {
                    managedVersions = new HashMap<Object, String>(this.managedVersions);
                }
                managedVersions.put(key, version);
            }
            final String scope = managedDependency.getScope();
            if (scope.length() > 0 && !managedScopes.containsKey(key)) {
                if (managedScopes == this.managedScopes) {
                    managedScopes = new HashMap<Object, String>(this.managedScopes);
                }
                managedScopes.put(key, scope);
            }
            final Boolean optional = managedDependency.getOptional();
            if (optional != null && !managedOptionals.containsKey(key)) {
                if (managedOptionals == this.managedOptionals) {
                    managedOptionals = new HashMap<Object, Boolean>(this.managedOptionals);
                }
                managedOptionals.put(key, optional);
            }
            final String localPath = managedDependency.getArtifact().getProperty("localPath", null);
            if (localPath != null && !managedLocalPaths.containsKey(key)) {
                if (managedLocalPaths == this.managedLocalPaths) {
                    managedLocalPaths = new HashMap<Object, String>(this.managedLocalPaths);
                }
                managedLocalPaths.put(key, localPath);
            }
            final Collection<Exclusion> exclusions = managedDependency.getExclusions();
            if (!exclusions.isEmpty()) {
                if (managedExclusions == this.managedExclusions) {
                    managedExclusions = new HashMap<Object, Collection<Exclusion>>(this.managedExclusions);
                }
                final Collection<Exclusion> managed = managedExclusions.computeIfAbsent(key, k -> new LinkedHashSet());
                managed.addAll(exclusions);
            }
        }
        return new ClassicDependencyManager(this.depth + 1, managedVersions, managedScopes, managedOptionals, managedLocalPaths, managedExclusions);
    }
    
    @Override
    public DependencyManagement manageDependency(final Dependency dependency) {
        Objects.requireNonNull(dependency, "dependency cannot be null");
        DependencyManagement management = null;
        final Object key = this.getKey(dependency.getArtifact());
        if (this.depth >= 2) {
            final String version = this.managedVersions.get(key);
            if (version != null) {
                management = new DependencyManagement();
                management.setVersion(version);
            }
            final String scope = this.managedScopes.get(key);
            if (scope != null) {
                if (management == null) {
                    management = new DependencyManagement();
                }
                management.setScope(scope);
                if (!"system".equals(scope) && dependency.getArtifact().getProperty("localPath", null) != null) {
                    final Map<String, String> properties = new HashMap<String, String>(dependency.getArtifact().getProperties());
                    properties.remove("localPath");
                    management.setProperties((Map)properties);
                }
            }
            if ("system".equals(scope) || (scope == null && "system".equals(dependency.getScope()))) {
                final String localPath = this.managedLocalPaths.get(key);
                if (localPath != null) {
                    if (management == null) {
                        management = new DependencyManagement();
                    }
                    final Map<String, String> properties2 = new HashMap<String, String>(dependency.getArtifact().getProperties());
                    properties2.put("localPath", localPath);
                    management.setProperties((Map)properties2);
                }
            }
            final Boolean optional = this.managedOptionals.get(key);
            if (optional != null) {
                if (management == null) {
                    management = new DependencyManagement();
                }
                management.setOptional(optional);
            }
        }
        final Collection<Exclusion> exclusions = this.managedExclusions.get(key);
        if (exclusions != null) {
            if (management == null) {
                management = new DependencyManagement();
            }
            final Collection<Exclusion> result = new LinkedHashSet<Exclusion>(dependency.getExclusions());
            result.addAll(exclusions);
            management.setExclusions((Collection)result);
        }
        return management;
    }
    
    private Object getKey(final Artifact a) {
        return new ClassicDependencyManager.Key(a);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (null == obj || !this.getClass().equals(obj.getClass())) {
            return false;
        }
        final ClassicDependencyManager that = (ClassicDependencyManager)obj;
        return this.depth == that.depth && this.managedVersions.equals(that.managedVersions) && this.managedScopes.equals(that.managedScopes) && this.managedOptionals.equals(that.managedOptionals) && this.managedExclusions.equals(that.managedExclusions);
    }
    
    @Override
    public int hashCode() {
        if (this.hashCode == 0) {
            int hash = 17;
            hash = hash * 31 + this.depth;
            hash = hash * 31 + this.managedVersions.hashCode();
            hash = hash * 31 + this.managedScopes.hashCode();
            hash = hash * 31 + this.managedOptionals.hashCode();
            hash = hash * 31 + this.managedExclusions.hashCode();
            this.hashCode = hash;
        }
        return this.hashCode;
    }
}
