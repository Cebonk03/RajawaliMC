/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.util.graph.manager;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.collection.DependencyManagement;
import org.eclipse.aether.collection.DependencyManager;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.Exclusion;

public final class ClassicDependencyManager
implements DependencyManager {
    private final int depth;
    private final Map<Object, String> managedVersions;
    private final Map<Object, String> managedScopes;
    private final Map<Object, Boolean> managedOptionals;
    private final Map<Object, String> managedLocalPaths;
    private final Map<Object, Collection<Exclusion>> managedExclusions;
    private int hashCode;
    private static transient /* synthetic */ String fiFRBsaEPp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ClassicDependencyManager() {
        this(0, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
    }

    private ClassicDependencyManager(int depth, Map<Object, String> managedVersions, Map<Object, String> managedScopes, Map<Object, Boolean> managedOptionals, Map<Object, String> managedLocalPaths, Map<Object, Collection<Exclusion>> managedExclusions) {
        this.depth = depth;
        this.managedVersions = managedVersions;
        this.managedScopes = managedScopes;
        this.managedOptionals = managedOptionals;
        this.managedLocalPaths = managedLocalPaths;
        this.managedExclusions = managedExclusions;
    }

    @Override
    public DependencyManager deriveChildManager(DependencyCollectionContext context) {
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
        for (Dependency managedDependency : context.getManagedDependencies()) {
            Collection<Exclusion> exclusions;
            String localPath;
            Boolean optional;
            String scope;
            Artifact artifact = managedDependency.getArtifact();
            Object key = this.getKey(artifact);
            String version = artifact.getVersion();
            if (version.length() > 0 && !managedVersions.containsKey(key)) {
                if (managedVersions == this.managedVersions) {
                    managedVersions = new HashMap<Object, String>(this.managedVersions);
                }
                managedVersions.put(key, version);
            }
            if ((scope = managedDependency.getScope()).length() > 0 && !managedScopes.containsKey(key)) {
                if (managedScopes == this.managedScopes) {
                    managedScopes = new HashMap<Object, String>(this.managedScopes);
                }
                managedScopes.put(key, scope);
            }
            if ((optional = managedDependency.getOptional()) != null && !managedOptionals.containsKey(key)) {
                if (managedOptionals == this.managedOptionals) {
                    managedOptionals = new HashMap<Object, Boolean>(this.managedOptionals);
                }
                managedOptionals.put(key, optional);
            }
            if ((localPath = managedDependency.getArtifact().getProperty("localPath", null)) != null && !managedLocalPaths.containsKey(key)) {
                if (managedLocalPaths == this.managedLocalPaths) {
                    managedLocalPaths = new HashMap<Object, String>(this.managedLocalPaths);
                }
                managedLocalPaths.put(key, localPath);
            }
            if ((exclusions = managedDependency.getExclusions()).isEmpty()) continue;
            if (managedExclusions == this.managedExclusions) {
                managedExclusions = new HashMap<Object, Collection<Exclusion>>(this.managedExclusions);
            }
            Collection managed = managedExclusions.computeIfAbsent(key, k -> new LinkedHashSet());
            managed.addAll(exclusions);
        }
        return new ClassicDependencyManager(this.depth + 1, managedVersions, managedScopes, managedOptionals, managedLocalPaths, managedExclusions);
    }

    @Override
    public DependencyManagement manageDependency(Dependency dependency) {
        Collection<Exclusion> exclusions;
        Objects.requireNonNull(dependency, "dependency cannot be null");
        DependencyManagement management = null;
        Object key = this.getKey(dependency.getArtifact());
        if (this.depth >= 2) {
            Boolean optional;
            String localPath;
            String scope;
            String version = this.managedVersions.get(key);
            if (version != null) {
                management = new DependencyManagement();
                management.setVersion(version);
            }
            if ((scope = this.managedScopes.get(key)) != null) {
                if (management == null) {
                    management = new DependencyManagement();
                }
                management.setScope(scope);
                if (!"system".equals(scope) && dependency.getArtifact().getProperty("localPath", null) != null) {
                    HashMap<String, String> properties = new HashMap<String, String>(dependency.getArtifact().getProperties());
                    properties.remove("localPath");
                    management.setProperties(properties);
                }
            }
            if (("system".equals(scope) || scope == null && "system".equals(dependency.getScope())) && (localPath = this.managedLocalPaths.get(key)) != null) {
                if (management == null) {
                    management = new DependencyManagement();
                }
                HashMap<String, String> properties = new HashMap<String, String>(dependency.getArtifact().getProperties());
                properties.put("localPath", localPath);
                management.setProperties(properties);
            }
            if ((optional = this.managedOptionals.get(key)) != null) {
                if (management == null) {
                    management = new DependencyManagement();
                }
                management.setOptional(optional);
            }
        }
        if ((exclusions = this.managedExclusions.get(key)) != null) {
            if (management == null) {
                management = new DependencyManagement();
            }
            LinkedHashSet<Exclusion> result = new LinkedHashSet<Exclusion>(dependency.getExclusions());
            result.addAll(exclusions);
            management.setExclusions(result);
        }
        return management;
    }

    private Object getKey(Artifact a) {
        return new Key(a);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (null == obj || !this.getClass().equals(obj.getClass())) {
            return false;
        }
        ClassicDependencyManager that = (ClassicDependencyManager)obj;
        return this.depth == that.depth && this.managedVersions.equals(that.managedVersions) && this.managedScopes.equals(that.managedScopes) && this.managedOptionals.equals(that.managedOptionals) && this.managedExclusions.equals(that.managedExclusions);
    }

    public int hashCode() {
        if (this.hashCode == 0) {
            int hash = 17;
            hash = hash * 31 + this.depth;
            hash = hash * 31 + this.managedVersions.hashCode();
            hash = hash * 31 + this.managedScopes.hashCode();
            hash = hash * 31 + this.managedOptionals.hashCode();
            this.hashCode = hash = hash * 31 + this.managedExclusions.hashCode();
        }
        return this.hashCode;
    }

    static class Key {
        private final Artifact artifact;
        private final int hashCode;

        Key(Artifact artifact) {
            this.artifact = artifact;
            int hash = 17;
            hash = hash * 31 + artifact.getGroupId().hashCode();
            this.hashCode = hash = hash * 31 + artifact.getArtifactId().hashCode();
        }

        public boolean equals(Object obj) {
            if (obj == this) {
                return true;
            }
            if (!(obj instanceof Key)) {
                return false;
            }
            Key that = (Key)obj;
            return this.artifact.getArtifactId().equals(that.artifact.getArtifactId()) && this.artifact.getGroupId().equals(that.artifact.getGroupId()) && this.artifact.getExtension().equals(that.artifact.getExtension()) && this.artifact.getClassifier().equals(that.artifact.getClassifier());
        }

        public int hashCode() {
            return this.hashCode;
        }
    }
}

