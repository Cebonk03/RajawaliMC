// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.artifact;

import java.util.Collections;
import java.util.HashMap;
import java.util.Objects;
import java.util.Map;

public final class DefaultArtifactType implements ArtifactType
{
    private final String id;
    private final String extension;
    private final String classifier;
    private final Map<String, String> properties;
    
    public DefaultArtifactType(final String id) {
        this(id, id, "", "none", false, false);
    }
    
    public DefaultArtifactType(final String id, final String extension, final String classifier, final String language) {
        this(id, extension, classifier, language, true, false);
    }
    
    public DefaultArtifactType(final String id, final String extension, final String classifier, final String language, final boolean constitutesBuildPath, final boolean includesDependencies) {
        this.id = Objects.requireNonNull(id, "type id cannot be null");
        if (id.length() == 0) {
            throw new IllegalArgumentException("type id cannot be empty");
        }
        this.extension = emptify(extension);
        this.classifier = emptify(classifier);
        final Map<String, String> props = new HashMap<String, String>();
        props.put("type", id);
        props.put("language", (language != null && language.length() > 0) ? language : "none");
        props.put("includesDependencies", Boolean.toString(includesDependencies));
        props.put("constitutesBuildPath", Boolean.toString(constitutesBuildPath));
        this.properties = Collections.unmodifiableMap((Map<? extends String, ? extends String>)props);
    }
    
    public DefaultArtifactType(final String id, final String extension, final String classifier, final Map<String, String> properties) {
        this.id = Objects.requireNonNull(id, "type id cannot be null");
        if (id.length() == 0) {
            throw new IllegalArgumentException("type id cannot be empty");
        }
        this.extension = emptify(extension);
        this.classifier = emptify(classifier);
        this.properties = AbstractArtifact.copyProperties((Map)properties);
    }
    
    private static String emptify(final String str) {
        return (str == null) ? "" : str;
    }
    
    @Override
    public String getId() {
        return this.id;
    }
    
    @Override
    public String getExtension() {
        return this.extension;
    }
    
    @Override
    public String getClassifier() {
        return this.classifier;
    }
    
    @Override
    public Map<String, String> getProperties() {
        return this.properties;
    }
}
