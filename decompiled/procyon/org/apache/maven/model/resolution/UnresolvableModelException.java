// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.resolution;

public class UnresolvableModelException extends Exception
{
    private final String groupId;
    private final String artifactId;
    private final String version;
    
    public UnresolvableModelException(final String message, final String groupId, final String artifactId, final String version, final Throwable cause) {
        super(message, cause);
        this.groupId = ((groupId != null) ? groupId : "");
        this.artifactId = ((artifactId != null) ? artifactId : "");
        this.version = ((version != null) ? version : "");
    }
    
    public UnresolvableModelException(final String message, final String groupId, final String artifactId, final String version) {
        super(message);
        this.groupId = ((groupId != null) ? groupId : "");
        this.artifactId = ((artifactId != null) ? artifactId : "");
        this.version = ((version != null) ? version : "");
    }
    
    public UnresolvableModelException(final Throwable cause, final String groupId, final String artifactId, final String version) {
        super(cause);
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.version = version;
    }
    
    public String getGroupId() {
        return this.groupId;
    }
    
    public String getArtifactId() {
        return this.artifactId;
    }
    
    public String getVersion() {
        return this.version;
    }
}
